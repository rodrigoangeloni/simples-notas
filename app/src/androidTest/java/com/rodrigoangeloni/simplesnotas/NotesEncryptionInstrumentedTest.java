package com.rodrigoangeloni.simplesnotas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Verifica en un dispositivo real que las notas se guardan cifradas (AES/GCM +
 * Android Keystore) y que se leen descifradas, manteniendo compatibilidad con
 * notas viejas en texto plano.
 */
@RunWith(AndroidJUnit4.class)
public class NotesEncryptionInstrumentedTest {

    private static final int TEST_USER_ID = 2147483000;

    @Test
    public void notasNuevasSeGuardanCifradasYSeLeenDescifradas() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper helper = new DatabaseHelper(context);
        String title = "TituloSecretoPrueba";
        String content = "ContenidoSecretoPrueba 123";
        deleteNotesForTestUser(helper);

        int noteId = -1;
        try {
            assertTrue(helper.insertNota(TEST_USER_ID, title, content));

            SQLiteDatabase db = SQLiteDatabase.openDatabase(
                    context.getDatabasePath("SimplesNotas.db").getPath(), null,
                    SQLiteDatabase.OPEN_READONLY);
            Cursor cursor = db.query("Notas", new String[]{"id_nota", "titulo", "contenido"},
                    "id_usuario=?", new String[]{String.valueOf(TEST_USER_ID)},
                    null, null, "id_nota DESC", "1");
            assertTrue(cursor.moveToFirst());
            noteId = cursor.getInt(0);
            String rawTitle = cursor.getString(1);
            String rawContent = cursor.getString(2);
            cursor.close();
            db.close();

            assertTrue("Titulo sin prefijo de cifrado: " + rawTitle, rawTitle.startsWith("enc:v1:"));
            assertTrue("Contenido sin prefijo de cifrado: " + rawContent, rawContent.startsWith("enc:v1:"));
            assertFalse(rawTitle.contains(title));
            assertFalse(rawContent.contains(content));

            Nota nota = helper.getNotaById(noteId);
            assertNotNull(nota);
            assertEquals(title, nota.getTitulo());
            assertEquals(content, nota.getContenido());

            assertTrue(helper.updateNota(noteId, "NuevoTitulo", "NuevoContenido"));
            Nota actualizada = helper.getNotaById(noteId);
            assertNotNull(actualizada);
            assertEquals("NuevoTitulo", actualizada.getTitulo());
            assertEquals("NuevoContenido", actualizada.getContenido());
        } finally {
            if (noteId != -1) {
                helper.deleteNota(noteId);
            } else {
                deleteNotesForTestUser(helper);
            }
            helper.close();
        }
    }

    @Test
    public void notaViejaEnTextoPlanoSeLeeTalCual() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper helper = new DatabaseHelper(context);
        deleteNotesForTestUser(helper);

        int noteId = -1;
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("titulo", "TituloViejo");
            values.put("contenido", "Contenido viejo en texto plano");
            values.put("id_usuario", TEST_USER_ID);
            noteId = (int) db.insert("Notas", null, values);
            db.close();
            assertTrue(noteId != -1);

            Nota nota = helper.getNotaById(noteId);
            assertNotNull(nota);
            assertEquals("TituloViejo", nota.getTitulo());
            assertEquals("Contenido viejo en texto plano", nota.getContenido());
        } finally {
            if (noteId != -1) {
                helper.deleteNota(noteId);
            } else {
                deleteNotesForTestUser(helper);
            }
            helper.close();
        }
    }

    private void deleteNotesForTestUser(DatabaseHelper helper) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("Notas", "id_usuario=?", new String[]{String.valueOf(TEST_USER_ID)});
        db.close();
    }
}
