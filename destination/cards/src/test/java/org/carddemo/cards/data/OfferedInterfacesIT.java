package org.carddemo.cards.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.cards.api.Cards;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What other contexts read of the files of cards, through the {@code api} package only, on the real database.
 * Expected values: the samples ({@code legacy/app/data/ASCII/cardxref.txt} and {@code carddata.txt}, the same
 * records as the EBCDIC files loaded) and decisions S5 and S11.
 */
class OfferedInterfacesIT {

    /** cardxref.txt:1: card 0500024453765740, customer 000000050, account 00000000050. */
    static final CardCrossReference FIRST = new CardCrossReference("0500024453765740", 50, 50);
    /** cardxref.txt:50 */
    static final CardCrossReference LAST = new CardCrossReference("9805583408996588", 40, 40);

    final TestDatabase.Barrier barrier = new TestDatabase.Barrier();

    @BeforeEach
    void load() {
        TestDatabase.empty();
        TestDatabase.loadCardData();
        TestDatabase.loadCardXref();
    }

    static <R> List<R> all(Browse<R> b) {
        List<R> out = new ArrayList<>();
        FileResult<R> r;
        while ((r = b.next()).condition() == FileCondition.NORMAL) {
            out.add(r.record().orElseThrow());
        }
        assertThat(r.condition()).isEqualTo(FileCondition.END_OF_FILE);
        return out;
    }

    @Test
    void read_by_card_number_found_and_not_found() {
        CardCrossReferences xref = CardCrossReferences.inBatch(TestDatabase.dataSource());
        assertThat(xref.readByCardNumber("0500024453765740")).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
        assertThat(xref.readByCardNumber("0000000000000000")).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** In the sample every account has one card: NORMAL (COACTVWC.cbl:727 then tests NORMAL and NOTFND). */
    @Test
    void read_by_account_of_the_sample_is_normal() {
        CardCrossReferences xref = CardCrossReferences.inBatch(TestDatabase.dataSource());
        assertThat(xref.readFirstByAccountId(50)).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
        assertThat(xref.readFirstByAccountId(99_999_999_999L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** Decision S11: the first card of an account is the first inserted, and DUPKEY says that more follow. */
    @Test
    void read_by_an_account_with_several_cards_gives_the_first_inserted_and_duplicate_not_verified_by_execution() {
        TestDatabase.jdbc().update("INSERT INTO cards.cardxref (xref_card_num, xref_cust_id, xref_acct_id, filler_bytes) VALUES"
                + " ('9999000000000002', 1, 77, ''), ('0000000000000002', 1, 77, '')");
        FileResult<CardCrossReference> r = CardCrossReferences.inBatch(TestDatabase.dataSource()).readFirstByAccountId(77);
        assertThat(r).isEqualTo(FileResult.of(FileCondition.DUPLICATE_ALTERNATE_KEY, new CardCrossReference("9999000000000002", 1, 77)));
    }

    /** CBEXPORT.cbl:393 and CBSTM03B.CBL:165 read the whole file in key order: the 50 records of the sample, in file order. */
    @Test
    void browse_by_card_number_gives_every_record_in_key_order() {
        List<CardCrossReference> all = all(CardCrossReferences.inBatch(TestDatabase.dataSource()).browseByCardNumber());
        assertThat(all).hasSize(50).startsWith(FIRST).endsWith(LAST);
        assertThat(all.stream().map(CardCrossReference::cardNumber)).containsExactlyElementsOf(
                TestDatabase.records("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS", 50).stream().map(x -> TestDatabase.text(x, 0, 16)).toList());
        TestDatabase.empty();
        assertThat(CardCrossReferences.inBatch(TestDatabase.dataSource()).browseByCardNumber().next())
                .as("an empty file: end of file at the first read").isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }

    /** CBEXPORT.cbl:513: every card in key order; carddata.txt:1 and :50. */
    @Test
    void browse_of_the_card_master_gives_every_card_in_key_order() {
        List<Card> all = all(Cards.inBatch(TestDatabase.dataSource()).browseByCardNumber());
        assertThat(all).hasSize(50).startsWith(CardDataFileIT.FIRST);
        assertThat(all.get(49).cardNumber()).isEqualTo("9805583408996588");
    }

    /** Decision S5: CLOSEFIL closes CCXREF and CXACAIX one by one (CLOSEFIL.jcl:27-29); each answers NOT_OPEN under its own name. */
    @Test
    void online_reads_answer_not_open_while_the_batch_window_has_closed_the_file() {
        CardCrossReferences xref = CardCrossReferences.online(TestDatabase.dataSource(), barrier);
        barrier.close("CXACAIX");
        assertThat(xref.readFirstByAccountId(50)).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(xref.readByCardNumber("0500024453765740").condition()).isEqualTo(FileCondition.NORMAL);
        barrier.close("CCXREF");
        assertThat(xref.readByCardNumber("0500024453765740")).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(xref.browseByCardNumber().next()).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        barrier.open("CXACAIX");
        barrier.open("CCXREF");
        assertThat(xref.readFirstByAccountId(50).condition()).isEqualTo(FileCondition.NORMAL);

        Cards cards = Cards.online(TestDatabase.dataSource(), barrier);
        barrier.close("CARDDAT");
        assertThat(cards.browseByCardNumber().next()).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(CardCrossReferences.inBatch(TestDatabase.dataSource()).readByCardNumber("0500024453765740").condition())
                .as("batch does not see the barrier").isEqualTo(FileCondition.NORMAL);
    }
}
