package org.carddemo.cards.api;

import javax.sql.DataSource;
import org.carddemo.cards.data.CardsOffered;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileResult;

/**
 * Reading the card cross-reference (AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS, owned by context cards, decision C1), for
 * the contexts that use it: accounts, authorizations, export-import, transactions (bounded-contexts/interfaces.md,
 * rows 1, 4, 8, 12). Read only: no program outside cards writes it. Results carry the condition the program tests.
 */
public interface CardCrossReferences {

    /**
     * READ by card number, the primary key: CBTRN02C ({@code app/cbl/CBTRN02C.cbl:383}), CBTRN03C
     * ({@code CBTRN03C.cbl:485}), COPAUA0C ({@code app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:477}), COTRN02C
     * ({@code COTRN02C.cbl:611}). NORMAL or NOT_FOUND (NOT_OPEN online while the batch window has closed the file).
     */
    FileResult<CardCrossReference> readByCardNumber(String cardNumber);

    /**
     * READ by account id through the non-unique alternate index CXACAIX: COACTVWC ({@code COACTVWC.cbl:727}),
     * COACTUPC ({@code COACTUPC.cbl:3654}), COPAUS0C ({@code COPAUS0C.cbl:818}), COTRN02C ({@code COTRN02C.cbl:578}),
     * COBIL00C ({@code COBIL00C.cbl:410}), CBACT04C ({@code CBACT04C.cbl:394}, READ ... KEY IS FD-XREF-ACCT-ID). The
     * first record of the account in the order of decision S11; DUPLICATE_ALTERNATE_KEY when the account has more.
     */
    FileResult<CardCrossReference> readFirstByAccountId(long accountId);

    /** Every record in card-number order (EBCDIC), from the first: CBEXPORT ({@code CBEXPORT.cbl:393}), CBSTM03B ({@code CBSTM03B.CBL:165}). */
    Browse<CardCrossReference> browseByCardNumber();

    /** For a batch step: the file is always open (the batch window concerns online access only). */
    static CardCrossReferences inBatch(DataSource database) {
        return CardsOffered.crossReferences(database, null);
    }

    /**
     * For an online task: CCXREF and its path CXACAIX answer NOT_OPEN while the batch window has closed them
     * (decision S5, {@code legacy/app/jcl/CLOSEFIL.jcl:27-29}), each under its own name.
     */
    static CardCrossReferences online(DataSource database, FileBarrier barrier) {
        return CardsOffered.crossReferences(database, java.util.Objects.requireNonNull(barrier, "barrier"));
    }
}
