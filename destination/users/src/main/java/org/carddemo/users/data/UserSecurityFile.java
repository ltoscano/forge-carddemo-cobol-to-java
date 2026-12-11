package org.carddemo.users.data;

import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.file.table.KeyedTable;
import org.carddemo.sharedcore.file.table.TableBrowse;
import org.carddemo.sharedcore.file.table.TableKey;
import org.carddemo.sharedcore.file.table.TableLayout;

/**
 * The user security file USRSEC ({@code AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS}, {@code legacy/app/csd/CARDDEMO.CSD:88-89})
 * on the table {@code users.usrsec} of the loader (migration V2), through the keyed table of the shared core
 * ({@link KeyedTable}): key SEC-USR-ID, 8 characters, padded with spaces as RIDFLD with KEYLENGTH 8 is
 * ({@code legacy/app/cbl/COUSR00C.cbl:588-591}); browses in EBCDIC key order (decision S3); every operation answers
 * NOT_OPEN while the barrier has closed USRSEC (decision S5: {@code legacy/app/jcl/CLOSEFIL.jcl:30}).
 *
 * <p>No alternate index is defined on USRSEC ({@code data/tables.json}: no alternate keys), so {@link #alternatePath}
 * refuses every path; the table has no {@code filler_bytes}: SEC-USR-FILLER is a field column. The program announces
 * its commands to {@link org.carddemo.sharedcore.program.Responses} itself: this class does not.
 */
public final class UserSecurityFile implements KeyedFile<String, SecUserData> {

    /** The CICS file name, {@code WS-USRSEC-FILE} ({@code legacy/app/cbl/COSGN00C.cbl}, {@code COUSR00C.cbl}). */
    public static final String NAME = "USRSEC";

    /** {@code users.usrsec}: the six fields of SEC-USER-DATA ({@code legacy/app/cpy/CSUSR01Y.cpy:17-23}), all text. */
    static final TableLayout<String, SecUserData> USRSEC = new TableLayout<>("users.usrsec",
            TableKey.character("sec_usr_id", SecUserData.SEC_USR_ID_LENGTH), SecUserData::secUsrId, null,
            List.of("sec_usr_id", "sec_usr_fname", "sec_usr_lname", "sec_usr_pwd", "sec_usr_type", "sec_usr_filler"),
            (rs, i) -> new SecUserData(text(rs.getString(1)), text(rs.getString(2)), text(rs.getString(3)),
                    text(rs.getString(4)), text(rs.getString(5)), text(rs.getString(6))),
            u -> new Object[] {u.secUsrId(), u.secUsrFname(), u.secUsrLname(), u.secUsrPwd(), u.secUsrType(), u.secUsrFiller()},
            null);

    private final KeyedTable<String, SecUserData> file;

    public UserSecurityFile(DataSource database, FileBarrier barrier) {
        this.file = new KeyedTable<>(database, USRSEC, NAME, barrier);
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public FileResult<SecUserData> read(String key) {
        return file.read(key);
    }

    @Override
    public FileResult<SecUserData> readForUpdate(String key) {
        return file.readForUpdate(key);
    }

    @Override
    public FileCondition rewrite(SecUserData record) {
        return file.rewrite(record);
    }

    @Override
    public FileCondition deleteHeld() {
        return file.deleteHeld();
    }

    @Override
    public FileCondition delete(String key) {
        return file.delete(key);
    }

    @Override
    public FileCondition write(SecUserData record) {
        return file.write(record);
    }

    /** STARTBR. The answer STARTBR itself gives is {@link UserBrowse#started()}. */
    @Override
    public UserBrowse startBrowse(String key, StartMode mode) {
        return new UserBrowse(file.startBrowse(key, mode));
    }

    @Override
    public <A> KeyedFile<A, SecUserData> alternatePath(String pathName, Class<A> keyType) {
        return file.alternatePath(pathName, keyType);
    }

    /**
     * A browse of USRSEC (STARTBR, READNEXT, READPREV, ENDBR): the browse of the shared core ({@link TableBrowse}),
     * under the name the programs of this context use.
     */
    public static final class UserBrowse implements Browse<SecUserData> {

        private final TableBrowse<SecUserData> browse;

        private UserBrowse(TableBrowse<SecUserData> browse) {
            this.browse = browse;
        }

        /** The answer of STARTBR: NORMAL, NOT_FOUND (nothing qualifies), NOT_OPEN. */
        public FileCondition started() {
            return browse.started();
        }

        @Override
        public FileResult<SecUserData> next() {
            return browse.next();
        }

        @Override
        public FileResult<SecUserData> previous() {
            return browse.previous();
        }

        /** ENDBR. */
        @Override
        public void close() {
            browse.close();
        }
    }

    private static String text(String column) {
        return ColumnText.fromColumn(column);
    }
}
