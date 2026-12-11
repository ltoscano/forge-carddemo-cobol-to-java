package org.carddemo.cards.data;

import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.table.KeyedTable;
import org.carddemo.sharedcore.file.table.TableKey;
import org.carddemo.sharedcore.file.table.TableLayout;
import org.carddemo.sharedcore.file.table.TableLayout.AlternateIndex;

/**
 * The two keyed files context cards owns, as the programs of the context use them, on the tables of the loader,
 * through the keyed table of the shared core ({@link KeyedTable}).
 *
 * <ul>
 *   <li>AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS, record {@code CVACT02Y:CARD-RECORD}, in {@code cards.carddata}: key
 *       CARD-NUM; alternate index AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX on CARD-ACCT-ID (CICS path CARDAIX). Names in
 *       the programs: CARDDAT online, CARDFILE in batch.</li>
 *   <li>AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS, record {@code CVACT03Y:CARD-XREF-RECORD}, in {@code cards.cardxref}:
 *       key XREF-CARD-NUM; alternate index AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX on XREF-ACCT-ID (CICS path
 *       CXACAIX). Names: CCXREF online, XREFFILE or CARDXREF in batch.</li>
 * </ul>
 *
 * Without a barrier the file is used by a batch step; with one, by an online task, and it answers NOT_OPEN while the
 * batch window has closed it (decision S5). {@code alternatePath(name, Long.class)} gives the alternate index.
 */
public final class CardFiles {

    /** A record written by WRITE keeps spaces in its FILLER, as every record of the samples has (decision D16 keeps the bytes; see the pull request of issue 1). */
    private static final byte EBCDIC_SPACE = 0x40;

    static final TableLayout<String, Card> CARD_DATA = new TableLayout<>("cards.carddata", TableKey.character("card_num", 16),
            Card::cardNumber, new AlternateIndex<>(TableKey.numeric("card_acct_id", 11), Card::accountId),
            List.of("card_num", "card_acct_id", "card_cvv_cd", "card_embossed_name", "card_expiraion_date", "card_active_status"),
            (rs, i) -> new Card(text(rs.getString(1)), rs.getLong(2), rs.getInt(3), text(rs.getString(4)),
                    text(rs.getString(5)), text(rs.getString(6))),
            c -> new Object[] {c.cardNumber(), c.accountId(), c.cvvCode(), c.embossedName(), c.expirationDate(), c.activeStatus()},
            spaces(59));

    static final TableLayout<String, CardCrossReference> CARD_XREF = new TableLayout<>("cards.cardxref",
            TableKey.character("xref_card_num", 16), CardCrossReference::cardNumber,
            new AlternateIndex<>(TableKey.numeric("xref_acct_id", 11), CardCrossReference::accountId),
            List.of("xref_card_num", "xref_cust_id", "xref_acct_id"),
            (rs, i) -> new CardCrossReference(text(rs.getString(1)), rs.getLong(2), rs.getLong(3)),
            x -> new Object[] {x.cardNumber(), x.customerId(), x.accountId()},
            spaces(14));

    private CardFiles() {
    }

    /** The card master for a batch step, under the DD name of the program (CARDFILE). */
    public static KeyedFile<String, Card> cardData(DataSource database, String ddName) {
        return new KeyedTable<>(database, CARD_DATA, ddName, null);
    }

    /**
     * The card master for a batch step, each record with the bytes of its FILLER X(59) (decision D16), for a program
     * that shows the whole record (CBACT02C, {@code legacy/app/cbl/CBACT02C.cbl:78,93}).
     */
    public static KeyedFile<String, TableLayout.WithFiller<Card>> cardDataWithFiller(DataSource database, String ddName) {
        return new KeyedTable<>(database, CARD_DATA.withFiller(), ddName, null);
    }

    /** The card master for an online task (CARDDAT; its path CARDAIX). */
    public static KeyedFile<String, Card> cardData(DataSource database, String fileName, FileBarrier barrier) {
        return new KeyedTable<>(database, CARD_DATA, fileName, barrier);
    }

    /** The cross-reference for a batch step, under the DD name of the program (XREFFILE). */
    public static KeyedFile<String, CardCrossReference> cardXref(DataSource database, String ddName) {
        return new KeyedTable<>(database, CARD_XREF, ddName, null);
    }

    /**
     * The cross-reference for a batch step, each record with the bytes of its FILLER X(14) (decision D16), for a
     * program that shows the whole record (CBACT03C, {@code legacy/app/cbl/CBACT03C.cbl:78,96}).
     */
    public static KeyedFile<String, TableLayout.WithFiller<CardCrossReference>> cardXrefWithFiller(DataSource database,
            String ddName) {
        return new KeyedTable<>(database, CARD_XREF.withFiller(), ddName, null);
    }

    /** The cross-reference for an online task (CCXREF; its path CXACAIX). */
    public static KeyedFile<String, CardCrossReference> cardXref(DataSource database, String fileName, FileBarrier barrier) {
        return new KeyedTable<>(database, CARD_XREF, fileName, barrier);
    }

    /**
     * Every record of a file in key order from the first, as a sequential READ (ACCESS SEQUENTIAL, no START) reads
     * it: END_OF_FILE at the end, and at once on an empty file.
     */
    public static <R> Browse<R> fromTheFirst(KeyedFile<String, R> file) {
        return KeyedTable.fromTheFirst(file);
    }

    private static String text(String column) {
        return ColumnText.fromColumn(column);
    }

    private static byte[] spaces(int n) {
        byte[] b = new byte[n];
        Arrays.fill(b, EBCDIC_SPACE);
        return b;
    }
}
