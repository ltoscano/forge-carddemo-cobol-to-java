package org.carddemo.cards.data;

import javax.sql.DataSource;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.cards.api.Cards;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;

/** The implementations of the {@code api} package: what other contexts read of the files of cards. */
public final class CardsOffered {

    private CardsOffered() {
    }

    /** Names of the online files ({@code legacy/app/csd/CARDDEMO.CSD}): the barrier of S5 closes them one by one. */
    static final String CCXREF = "CCXREF";
    static final String CXACAIX = "CXACAIX";
    static final String CARDDAT = "CARDDAT";

    public static CardCrossReferences crossReferences(DataSource database, FileBarrier barrierOrNull) {
        KeyedFile<String, CardCrossReference> file = barrierOrNull == null
                ? CardFiles.cardXref(database, "XREFFILE") : CardFiles.cardXref(database, CCXREF, barrierOrNull);
        KeyedFile<Long, CardCrossReference> byAccount = file.alternatePath(barrierOrNull == null ? "XREFFILE" : CXACAIX, Long.class);
        return new CardCrossReferences() {
            @Override
            public FileResult<CardCrossReference> readByCardNumber(String cardNumber) {
                return file.read(cardNumber);
            }

            @Override
            public FileResult<CardCrossReference> readFirstByAccountId(long accountId) {
                return byAccount.read(accountId);
            }

            @Override
            public Browse<CardCrossReference> browseByCardNumber() {
                return CardFiles.fromTheFirst(file);
            }
        };
    }

    public static Cards cards(DataSource database, FileBarrier barrierOrNull) {
        KeyedFile<String, Card> file = barrierOrNull == null
                ? CardFiles.cardData(database, "CARDFILE") : CardFiles.cardData(database, CARDDAT, barrierOrNull);
        return () -> CardFiles.fromTheFirst(file);
    }
}
