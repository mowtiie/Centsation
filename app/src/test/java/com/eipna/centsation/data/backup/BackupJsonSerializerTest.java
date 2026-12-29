package com.eipna.centsation.data.backup;

import com.eipna.centsation.domain.model.BackupData;
import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.model.UnsupportedBackupVersionException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class BackupJsonSerializerTest {

    private final BackupJsonSerializer serializer = new BackupJsonSerializer();

    /** A file exactly as version 1.7.2 of the app wrote it (no "version" key). */
    private static final String V1_FILE = "{\"savings\":[{\"id\":\"a\",\"name\":\"Trip\",\"current_saving\":10.5,"
            + "\"goal\":100,\"notes\":\"\",\"is_archived\":0,\"deadline\":0}],\"transactions\":[{\"id\":1,"
            + "\"saving_id\":\"a\",\"amount\":10.5,\"type\":\"Created\",\"date\":1700000000000}]}";

    private static BackupData sample() {
        Saving trip = new Saving("a", "Trip", 10.5, 100, "Beach", false, 1_800_000_000_000L, "EUR");
        Saving old = new Saving("b", "Old", 0, 50, "", true, Saving.NO_DEADLINE);
        Transaction created = new Transaction(Transaction.NEW_ID, "a", 10.5, TransactionType.CREATED, 1L);
        Transaction withdraw = new Transaction(Transaction.NEW_ID, "a", 2, TransactionType.WITHDRAW, 2L, "Tickets");
        return new BackupData(Arrays.asList(trip, old), Arrays.asList(created, withdraw), 0);
    }

    private static String json(String savings, String transactions) {
        return "{\"savings\":" + savings + ",\"transactions\":" + transactions + "}";
    }

    private static final String GOOD_SAVING = "{\"id\":\"a\",\"name\":\"T\",\"current_saving\":1,\"goal\":2,\"is_archived\":0}";

    @Test
    public void roundTrip_preservesEverything() throws Exception {
        BackupData original = sample();

        BackupData parsed = serializer.parse(serializer.serialize(original));

        assertEquals(original.getSavings(), parsed.getSavings());
        assertEquals(original.getTransactions(), parsed.getTransactions());
        assertEquals(0, parsed.getSkippedTransactions());
    }

    @Test
    public void serialize_writesVersion3() throws Exception {
        JSONObject root = new JSONObject(serializer.serialize(sample()));

        assertEquals(3, root.getInt("version"));
    }

    @Test
    public void serialize_keepsTheKeysAndTypesTheOldImporterReads() throws Exception {
        JSONObject root = new JSONObject(serializer.serialize(sample()));

        JSONObject saving = root.getJSONArray("savings").getJSONObject(0);
        assertEquals("a", saving.getString("id"));
        assertEquals("Trip", saving.getString("name"));
        assertEquals(10.5, saving.getDouble("current_saving"), 0.0);
        assertEquals(100, saving.getDouble("goal"), 0.0);
        assertEquals("Beach", saving.getString("notes"));
        assertEquals(0, saving.getInt("is_archived"));
        assertEquals(1_800_000_000_000L, saving.getLong("deadline"));
        assertEquals(1, root.getJSONArray("savings").getJSONObject(1).getInt("is_archived"));

        JSONArray transactions = root.getJSONArray("transactions");
        JSONObject withdraw = transactions.getJSONObject(1);
        assertEquals("a", withdraw.getString("saving_id"));
        assertEquals(2, withdraw.getDouble("amount"), 0.0);
        assertEquals("Withdraw", withdraw.getString("type"));
        assertEquals(2L, withdraw.getLong("date"));
        assertTrue(withdraw.has("id"));
        assertEquals("EUR", saving.getString("currency"));
        assertEquals("Tickets", withdraw.getString("note"));
        assertFalse(root.getJSONArray("savings").getJSONObject(1).has("currency"));
        assertFalse(transactions.getJSONObject(0).has("note"));
    }

    @Test
    public void parse_readsAVersion1FileWithoutAVersionKey() throws Exception {
        BackupData data = serializer.parse(V1_FILE);

        assertEquals(1, data.getSavings().size());
        assertEquals(new Saving("a", "Trip", 10.5, 100, "", false, 0), data.getSavings().get(0));
        assertEquals(1, data.getTransactions().size());
        assertEquals(TransactionType.CREATED, data.getTransactions().get(0).getType());
        assertEquals(1700000000000L, data.getTransactions().get(0).getDate());
    }

    @Test
    public void parse_missingNotesAndDeadline_useDefaults() throws Exception {
        BackupData data = serializer.parse(json("[" + GOOD_SAVING + "]", "[]"));

        assertEquals("", data.getSavings().get(0).getNotes());
        assertFalse(data.getSavings().get(0).hasDeadline());
    }

    @Test
    public void parse_readsAVersion2File() throws Exception {
        BackupData data = serializer.parse("{\"version\":2,\"savings\":[" + GOOD_SAVING + "],"
                + "\"transactions\":[{\"saving_id\":\"a\",\"amount\":1,\"type\":\"Created\",\"date\":1}]}");

        assertNull(data.getSavings().get(0).getCurrencyCode());
        assertEquals("", data.getTransactions().get(0).getNote());
    }

    @Test
    public void parse_unknownOrNullCurrency_followsTheAppSetting() throws Exception {
        String savings = "[{\"id\":\"a\",\"name\":\"T\",\"current_saving\":1,\"goal\":2,\"is_archived\":0,\"currency\":\"XXX\"},"
                + "{\"id\":\"b\",\"name\":\"T\",\"current_saving\":1,\"goal\":2,\"is_archived\":0,\"currency\":null}]";

        BackupData data = serializer.parse(json(savings, "[]"));

        assertNull(data.getSavings().get(0).getCurrencyCode());
        assertNull(data.getSavings().get(1).getCurrencyCode());
    }

    @Test
    public void parse_emptyLists_areFine() throws Exception {
        BackupData data = serializer.parse(json("[]", "[]"));

        assertTrue(data.getSavings().isEmpty());
        assertTrue(data.getTransactions().isEmpty());
    }

    @Test
    public void parse_newerVersion_isRejectedWithItsNumber() {
        try {
            serializer.parse("{\"version\":4,\"savings\":[],\"transactions\":[]}");
            fail("expected UnsupportedBackupVersionException");
        } catch (UnsupportedBackupVersionException e) {
            assertEquals(4, e.getVersion());
        } catch (BackupFormatException e) {
            fail("wrong exception type: " + e);
        }
    }

    @Test(expected = BackupFormatException.class)
    public void parse_versionZero_isRejected() throws Exception {
        serializer.parse("{\"version\":0,\"savings\":[],\"transactions\":[]}");
    }

    @Test(expected = BackupFormatException.class)
    public void parse_notJson_isRejected() throws Exception {
        serializer.parse("this is not json");
    }

    @Test(expected = BackupFormatException.class)
    public void parse_missingLists_isRejected() throws Exception {
        serializer.parse("{\"savings\":[]}");
    }

    @Test(expected = BackupFormatException.class)
    public void parse_savingWithoutAName_rejectsTheWholeFile() throws Exception {
        serializer.parse(json("[{\"id\":\"a\",\"current_saving\":1,\"goal\":2,\"is_archived\":0}]", "[]"));
    }

    @Test(expected = BackupFormatException.class)
    public void parse_savingWithEmptyId_rejectsTheWholeFile() throws Exception {
        serializer.parse(json("[{\"id\":\" \",\"name\":\"T\",\"current_saving\":1,\"goal\":2,\"is_archived\":0}]", "[]"));
    }

    @Test(expected = BackupFormatException.class)
    public void parse_nonFiniteAmount_rejectsTheWholeFile() throws Exception {
        serializer.parse(json("[{\"id\":\"a\",\"name\":\"T\",\"current_saving\":\"NaN\",\"goal\":2,\"is_archived\":0}]", "[]"));
    }

    @Test
    public void parse_unreadableTransactions_areSkippedAndCounted() throws Exception {
        String transactions = "["
                + "{\"saving_id\":\"a\",\"amount\":5,\"type\":\"Deposit\",\"date\":1},"
                + "{\"saving_id\":\"a\",\"amount\":5,\"type\":\"Refund\",\"date\":2},"
                + "{\"saving_id\":\"a\",\"amount\":-5,\"type\":\"Deposit\",\"date\":3},"
                + "{\"saving_id\":\"a\",\"amount\":\"NaN\",\"type\":\"Deposit\",\"date\":4},"
                + "{\"amount\":5,\"type\":\"Deposit\",\"date\":5}"
                + "]";

        BackupData data = serializer.parse(json("[" + GOOD_SAVING + "]", transactions));

        assertEquals(1, data.getSavings().size());
        assertEquals(Collections.singletonList(TransactionType.DEPOSIT), Collections.singletonList(data.getTransactions().get(0).getType()));
        assertEquals(1, data.getTransactions().size());
        assertEquals(4, data.getSkippedTransactions());
    }

    @Test
    public void parse_zeroAmountTransaction_isKeptBecauseASavingCanStartAtZero() throws Exception {
        BackupData data = serializer.parse(json("[" + GOOD_SAVING + "]",
                "[{\"saving_id\":\"a\",\"amount\":0,\"type\":\"Created\",\"date\":1}]"));

        assertEquals(1, data.getTransactions().size());
        assertEquals(0, data.getSkippedTransactions());
    }
}
