package org.carddemo.users.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.testing.InMemoryFileBarrier;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * USRSEC on the real database, migrated with the loader's own migrations (the schema of the product, read from the
 * loader module's sources so that the two cannot drift): {@link ProductDatabase}, the test database of every module.
 * Expected values come from the sample data of the legacy, the copybook, the collation vectors produced by executing
 * COBOL, and the semantics the shared core promises
 * ({@code shared-core/src/test/java/org/carddemo/sharedcore/file/KeyedFileSemanticsTest.java}); the CICS conditions are
 * from the IBM documentation and are not verified by execution (no CICS runs here).
 */
class UserSecurityFileIT {

    static final Path SAMPLE = ProductDatabase.legacy().resolve("app/data/EBCDIC/AWS.M2.CARDDEMO.USRSEC.PS");

    static DataSource database;
    static JdbcClient sql;

    final InMemoryFileBarrier barrier = new InMemoryFileBarrier();
    UserSecurityFile usrsec;

    @BeforeAll
    static void startDatabase() {
        database = ProductDatabase.dataSource();
        sql = JdbcClient.create(database);
    }

    @BeforeEach
    void emptyFile() {
        sql.sql("TRUNCATE users.usrsec").update();
        usrsec = new UserSecurityFile(database, barrier);
    }

    /** The 10 records of the sample, decoded from cp037 at the offsets of CSUSR01Y.cpy:18-23. */
    static List<SecUserData> sample() throws IOException {
        byte[] all = Files.readAllBytes(SAMPLE);
        assertThat(all.length).isEqualTo(800);
        List<SecUserData> records = new ArrayList<>();
        for (int at = 0; at < all.length; at += 80) {
            byte[] r = Arrays.copyOfRange(all, at, at + 80);
            records.add(new SecUserData(text(r, 0, 8), text(r, 8, 20), text(r, 28, 20), text(r, 48, 8), text(r, 56, 1),
                    text(r, 57, 23)));
        }
        return records;
    }

    @Test
    void the_sample_is_written_and_read_back_field_by_field() throws IOException {
        for (SecUserData r : sample()) {
            assertThat(usrsec.write(r)).isEqualTo(FileCondition.NORMAL);
        }
        // AWS.M2.CARDDEMO.USRSEC.PS, record 1 (bytes 0-79)
        FileResult<SecUserData> r = usrsec.read("ADMIN001");
        assertThat(r.condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(r.record()).contains(new SecUserData("ADMIN001", "MARGARET", "GOLD", "PASSWORD", "A", ""));
        // record 10 (bytes 720-799)
        assertThat(usrsec.read("USER0005").record().orElseThrow().secUsrLname()).isEqualTo("TING                ");
        assertThat(sql.sql("SELECT count(*) FROM users.usrsec").query(Integer.class).single()).isEqualTo(10);
    }

    @Test
    void read_of_a_missing_key_is_not_found() {
        usrsec.write(user("ADMIN001"));
        assertThat(usrsec.read("ADMIN002").condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(usrsec.read("ADMIN002").record()).isEmpty();
    }

    /** RIDFLD is 8 characters: a shorter id is the same key padded with spaces. */
    @Test
    void a_key_is_padded_with_spaces_to_eight_characters() {
        usrsec.write(user("USER1"));
        assertThat(usrsec.read("USER1   ").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.read("USER1").record().orElseThrow().secUsrId()).isEqualTo("USER1   ");
        assertThatThrownBy(() -> usrsec.read("USER00001")).isInstanceOf(IllegalArgumentException.class);
    }

    /** DFHRESP(DUPREC) on WRITE (COUSR01C.cbl:261): the record already there is not changed. */
    @Test
    void write_of_an_existing_key_is_duplicate_and_changes_nothing() {
        assertThat(usrsec.write(user("ADMIN001"))).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.write(new SecUserData("ADMIN001", "OTHER", "OTHER", "OTHER", "U", ""))).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(usrsec.read("ADMIN001").record().orElseThrow().secUsrFname()).isEqualTo(pad("FIRST", 20));
    }

    /** A duplicate WRITE inside a unit of work leaves it usable: COUSR01C goes on after DUPREC and the task commits. */
    @Test
    void a_duplicate_write_does_not_abort_the_unit_of_work() {
        usrsec.write(user("ADMIN001"));
        TransactionTemplate uow = new TransactionTemplate(new DataSourceTransactionManager(database));
        FileCondition after = uow.execute(s -> {
            UserSecurityFile inTask = new UserSecurityFile(database, barrier);
            assertThat(inTask.write(user("ADMIN001"))).isEqualTo(FileCondition.DUPLICATE_KEY);
            return inTask.write(user("ADMIN002"));
        });
        assertThat(after).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.read("ADMIN002").condition()).isEqualTo(FileCondition.NORMAL);
    }

    /**
     * Browse in EBCDIC order (decision S3), not in the order of the column (COLLATE "C"). The expected order is the one
     * of shared-core/src/test/resources/vectors/collation.txt, produced by COBOL with an EBCDIC collating sequence:
     * line 20 a &lt; z, line 49 z &lt; A, line 3 A &lt; Z, line 37 Z &lt; 0, line 172 A1 &lt; 1A.
     */
    @Test
    void browse_is_in_ebcdic_key_order_lower_case_then_upper_case_then_digits() {
        for (String id : List.of("1USER001", "USER0001", "admin001", "ADMIN001", "zed00001")) {
            usrsec.write(user(id));
        }
        List<String> ids = new ArrayList<>();
        try (UserSecurityFile.UserBrowse b = usrsec.startBrowse("\0\0\0\0\0\0\0\0", StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.started()).isEqualTo(FileCondition.NORMAL);
            for (FileResult<SecUserData> r = b.next(); r.condition() == FileCondition.NORMAL; r = b.next()) {
                ids.add(r.record().orElseThrow().secUsrId());
            }
        }
        assertThat(ids).containsExactly("admin001", "zed00001", "ADMIN001", "USER0001", "1USER001");
        // the column alone would give another order: the test tells the two apart
        assertThat(sql.sql("SELECT sec_usr_id FROM users.usrsec ORDER BY sec_usr_id").query(String.class).list())
                .containsExactly("1USER001", "ADMIN001", "USER0001", "admin001", "zed00001");
    }

    @Test
    void start_gteq_on_a_missing_key_positions_on_the_next_and_equal_is_not_found() {
        for (String id : List.of("ADMIN001", "ADMIN003", "USER0001")) {
            usrsec.write(user(id));
        }
        UserSecurityFile.UserBrowse gteq = usrsec.startBrowse("ADMIN002", StartMode.GREATER_OR_EQUAL);
        assertThat(gteq.started()).isEqualTo(FileCondition.NORMAL);
        assertThat(gteq.next().record().orElseThrow().secUsrId()).isEqualTo("ADMIN003");
        UserSecurityFile.UserBrowse equal = usrsec.startBrowse("ADMIN002", StartMode.EQUAL);
        assertThat(equal.started()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(equal.next().condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(equal.previous().condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(usrsec.startBrowse("ADMIN003", StartMode.EQUAL).next().record().orElseThrow().secUsrId()).isEqualTo("ADMIN003");
    }

    /**
     * STARTBR with a key of HIGH-VALUES positions at the end of the file (COUSR00C.cbl:263 moves HIGH-VALUES to the key
     * before its STARTBR): STARTBR is NORMAL, a READNEXT right after it is NOTFND, a READPREV gives the last record.
     * Not verified by execution (no CICS runs here); from the IBM CICS TS 6.x API reference:
     * STARTBR, RIDFLD (https://www.ibm.com/docs/en/cics-ts/6.x?topic=summary-startbr): "For VSAM, a full record id of
     * X'FF's indicates that the browse is to be positioned at the end of the data set in preparation for a backwards
     * browse using READPREV commands."
     * READNEXT, NOTFND (https://www.ibm.com/docs/en/cics-ts/6.x?topic=summary-readnext): "This may occur if the
     * READNEXT command immediately follows a STARTBR command that specified the key of the last record in the data set
     * (a complete key of X'FF's)."
     */
    @Test
    void start_at_high_values_positions_at_the_end_not_verified_by_execution() {
        usrsec.write(user("USER0001"));
        UserSecurityFile.UserBrowse b = usrsec.startBrowse("\u009f".repeat(8), StartMode.GREATER_OR_EQUAL); // HIGH-VALUES in cp037
        assertThat(b.started()).isEqualTo(FileCondition.NORMAL);
        assertThat(b.next().condition()).isEqualTo(FileCondition.NOT_FOUND);
        UserSecurityFile.UserBrowse back = usrsec.startBrowse("\u009f".repeat(8), StartMode.GREATER_OR_EQUAL);
        assertThat(back.started()).isEqualTo(FileCondition.NORMAL);
        assertThat(id(back.previous())).isEqualTo("USER0001");
    }

    /** READPREV after READNEXT returns the same record (IBM CICS documentation; KeyedFileSemanticsTest). */
    @Test
    void changing_direction_returns_the_last_record_again_and_ends_at_either_end() {
        for (String id : List.of("USER0001", "USER0002", "USER0003")) {
            usrsec.write(user(id));
        }
        UserSecurityFile.UserBrowse b = usrsec.startBrowse("USER0001", StartMode.GREATER_OR_EQUAL);
        assertThat(id(b.next())).isEqualTo("USER0001");
        assertThat(id(b.next())).isEqualTo("USER0002");
        assertThat(id(b.previous())).isEqualTo("USER0002");
        assertThat(id(b.previous())).isEqualTo("USER0001");
        assertThat(b.previous().condition()).isEqualTo(FileCondition.END_OF_FILE);
        UserSecurityFile.UserBrowse fromTop = usrsec.startBrowse("USER0002", StartMode.GREATER_OR_EQUAL);
        assertThat(id(fromTop.next())).isEqualTo("USER0002");
        assertThat(id(fromTop.next())).isEqualTo("USER0003");
        assertThat(fromTop.next().condition()).isEqualTo(FileCondition.END_OF_FILE);
        fromTop.close();
        assertThat(fromTop.next().condition()).as("after ENDBR").isEqualTo(FileCondition.INVALID_REQUEST);
    }

    /** COUSR00C pages back: STARTBR on the first key of the page, then READPREV returns that record first (COUSR00C.cbl:336-360). */
    @Test
    void readprev_right_after_start_returns_the_start_record_then_earlier_ones() {
        for (String id : List.of("USER0001", "USER0002", "USER0003")) {
            usrsec.write(user(id));
        }
        UserSecurityFile.UserBrowse b = usrsec.startBrowse("USER0003", StartMode.GREATER_OR_EQUAL);
        assertThat(id(b.previous())).isEqualTo("USER0003");
        assertThat(id(b.previous())).isEqualTo("USER0002");
    }

    /** READ UPDATE then REWRITE (COUSR02C.cbl:322-377); the hold is released by the REWRITE. */
    @Test
    void rewrite_needs_a_read_for_update_of_the_same_key() {
        usrsec.write(user("USER0001"));
        usrsec.write(user("USER0002"));
        SecUserData changed = new SecUserData("USER0001", "NEW", "NAME", "SECRET", "A", "");
        assertThat(usrsec.rewrite(changed)).as("no READ UPDATE").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(usrsec.readForUpdate("USER0002").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.rewrite(changed)).as("another key is held").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(usrsec.readForUpdate("USER0001").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.rewrite(changed)).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.read("USER0001").record()).contains(changed);
        assertThat(usrsec.rewrite(changed)).as("hold released").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(usrsec.readForUpdate("NOBODY").condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(usrsec.deleteHeld()).as("a failed READ UPDATE holds nothing").isEqualTo(FileCondition.INVALID_REQUEST);
    }

    /** READ UPDATE then DELETE (COUSR03C.cbl:269-323), and DELETE by key. */
    @Test
    void delete_of_the_held_record_and_by_key() {
        usrsec.write(user("USER0001"));
        usrsec.write(user("USER0002"));
        assertThat(usrsec.deleteHeld()).isEqualTo(FileCondition.INVALID_REQUEST);
        usrsec.readForUpdate("USER0001");
        assertThat(usrsec.deleteHeld()).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.read("USER0001").condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(usrsec.deleteHeld()).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(usrsec.delete("USER0002")).isEqualTo(FileCondition.NORMAL);
        assertThat(usrsec.delete("USER0002")).isEqualTo(FileCondition.NOT_FOUND);
    }

    /** Within a unit of work READ UPDATE holds the row until the unit of work ends (S13). */
    @Test
    void read_for_update_locks_the_row_until_the_unit_of_work_ends() {
        usrsec.write(user("USER0001"));
        TransactionTemplate uow = new TransactionTemplate(new DataSourceTransactionManager(database));
        uow.executeWithoutResult(s -> {
            new UserSecurityFile(database, barrier).readForUpdate("USER0001");
            assertThat(lockedElsewhere("USER0001")).as("while the unit of work is open").isTrue();
        });
        assertThat(lockedElsewhere("USER0001")).as("after it ended").isFalse();
    }

    /** Decision S5: CLOSEFIL.jcl:30 closes USRSEC; online access then answers NOT_OPEN, and OPENFIL reopens it. */
    @Test
    void a_closed_file_answers_not_open() {
        usrsec.write(user("USER0001"));
        barrier.close("USRSEC");
        assertThat(usrsec.read("USER0001").condition()).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(usrsec.readForUpdate("USER0001").condition()).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(usrsec.write(user("USER0002"))).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(usrsec.rewrite(user("USER0001"))).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(usrsec.delete("USER0001")).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(usrsec.deleteHeld()).isEqualTo(FileCondition.NOT_OPEN);
        UserSecurityFile.UserBrowse b = usrsec.startBrowse("USER0001", StartMode.EQUAL);
        assertThat(b.started()).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(b.next().condition()).isEqualTo(FileCondition.NOT_OPEN);
        barrier.open("USRSEC");
        assertThat(usrsec.read("USER0001").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(sql.sql("SELECT count(*) FROM users.usrsec").query(Integer.class).single()).as("nothing was written or deleted").isEqualTo(1);
    }

    /**
     * LOW-VALUES are stored as the loader stores them (ColumnText, decision D15: X'00' as U+2400), so a record the
     * loader wrote is found by a program, and a record a program wrote is unloaded by the loader. COUSR00C starts a
     * browse on LOW-VALUES (COUSR00C.cbl:219, 240): X'00' sorts before every other key.
     */
    @Test
    void low_values_are_stored_as_the_loader_stores_them_and_sort_first() {
        sql.sql("INSERT INTO users.usrsec VALUES ('␀␀␀␀␀␀␀␀', 'A', 'B', 'C', 'U', '')").update();
        usrsec.write(new SecUserData("USER0001", "LOW\0", "", "", "U", ""));
        assertThat(usrsec.read("\0\0\0\0\0\0\0\0").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(sql.sql("SELECT sec_usr_fname FROM users.usrsec WHERE sec_usr_id = 'USER0001'").query(String.class).single())
                .isEqualTo("LOW␀" + " ".repeat(16));
        assertThat(usrsec.read("USER0001").record().orElseThrow().secUsrFname()).isEqualTo("LOW\0" + " ".repeat(16));
        UserSecurityFile.UserBrowse b = usrsec.startBrowse("\0\0\0\0\0\0\0\0", StartMode.GREATER_OR_EQUAL);
        assertThat(id(b.next())).isEqualTo("\0\0\0\0\0\0\0\0");
        assertThat(id(b.next())).isEqualTo("USER0001");
    }

    /** No alternate index is defined on USRSEC (data/tables.json: alternate_keys is empty; CARDDEMO.CSD:88-89). */
    @Test
    void there_is_no_alternate_path() {
        assertThatThrownBy(() -> usrsec.alternatePath("USRSECAIX", String.class)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fields_are_padded_and_too_long_values_refused() {
        assertThat(user("A").secUsrFiller()).isEqualTo(" ".repeat(23));
        assertThatThrownBy(() -> new SecUserData("A", "x".repeat(21), "", "", "U", "")).isInstanceOf(IllegalArgumentException.class);
    }

    private static boolean lockedElsewhere(String id) {
        try (Connection c = database.getConnection(); Statement s = c.createStatement()) {
            s.executeQuery("SELECT 1 FROM users.usrsec WHERE sec_usr_id = '" + id + "' FOR UPDATE NOWAIT").close();
            return false;
        } catch (SQLException e) {
            if ("55P03".equals(e.getSQLState())) { // lock_not_available
                return true;
            }
            throw new IllegalStateException(e);
        }
    }

    private static SecUserData user(String id) {
        return new SecUserData(id, "FIRST", "LAST", "PASSWORD", "U", "");
    }

    private static String id(FileResult<SecUserData> r) {
        assertThat(r.condition()).isEqualTo(FileCondition.NORMAL);
        return r.record().orElseThrow().secUsrId();
    }

    private static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }

    private static String text(byte[] record, int offset, int length) {
        return CodePage.CP037.decode(Arrays.copyOfRange(record, offset, offset + length));
    }
}
