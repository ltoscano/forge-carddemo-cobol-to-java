package org.carddemo.cards.api;

import javax.sql.DataSource;
import org.carddemo.cards.data.CardsOffered;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;

/** Reading the card master (AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS) for context export-import (interfaces.md, row 7). */
public interface Cards {

    /** Every card in card-number order (EBCDIC), from the first: CBEXPORT ({@code app/cbl/CBEXPORT.cbl:513}). */
    Browse<Card> browseByCardNumber();

    /** For a batch step (CBEXPORT): the file is always open. */
    static Cards inBatch(DataSource database) {
        return CardsOffered.cards(database, null);
    }

    /** For an online task: CARDDAT answers NOT_OPEN while the batch window has closed it (decision S5). */
    static Cards online(DataSource database, FileBarrier barrier) {
        return CardsOffered.cards(database, java.util.Objects.requireNonNull(barrier, "barrier"));
    }
}
