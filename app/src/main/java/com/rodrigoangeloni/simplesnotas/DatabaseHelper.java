package com.rodrigoangeloni.simplesnotas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SimplesNotas.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla Usuarios
    private static final String TABLE_USUARIOS = "Usuarios";
    private static final String COLUMN_ID_USUARIO = "id_usuario";
    private static final String COLUMN_NOMBRE_USUARIO = "nombre_usuario";
    private static final String COLUMN_CONTRASENA = "contrasena";
    private static final String COLUMN_SALT = "salt";

    // Tabla Notas
    private static final String TABLE_NOTAS = "Notas";
    private static final String COLUMN_ID_NOTA = "id_nota";
    private static final String COLUMN_TITULO = "titulo";
    private static final String COLUMN_CONTENIDO = "contenido";
    private static final String COLUMN_FECHA_MODIFICACION = "fecha_modificacion";
    private static final String COLUMN_ID_USUARIO_FK = "id_usuario";

    private static final String TAG = "DatabaseHelper";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEY_ALIAS = "simples_notas_notes_key";
    private static final String ENCRYPTED_PREFIX = "enc:v1:";
    private static final int IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsuariosTable = "CREATE TABLE " + TABLE_USUARIOS + " (" +
                COLUMN_ID_USUARIO + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOMBRE_USUARIO + " TEXT UNIQUE NOT NULL, " +
                COLUMN_CONTRASENA + " TEXT NOT NULL, " +
                COLUMN_SALT + " TEXT NOT NULL)";
        db.execSQL(createUsuariosTable);

        String createNotasTable = "CREATE TABLE " + TABLE_NOTAS + " (" +
                COLUMN_ID_NOTA + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITULO + " TEXT NOT NULL, " +
                COLUMN_CONTENIDO + " TEXT NOT NULL, " +
                COLUMN_FECHA_MODIFICACION + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COLUMN_ID_USUARIO_FK + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_ID_USUARIO_FK + ") REFERENCES " + TABLE_USUARIOS + "(" + COLUMN_ID_USUARIO + "))";
        db.execSQL(createNotasTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
        onCreate(db);
    }

    // Método para registrar un usuario
    public boolean registerUser(String nombreUsuario, String contrasena) {
        SQLiteDatabase db = this.getWritableDatabase();
        String salt = generateSalt();
        String hashedPassword = hashPassword(contrasena, salt);

        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE_USUARIO, nombreUsuario);
        values.put(COLUMN_CONTRASENA, hashedPassword);
        values.put(COLUMN_SALT, salt);

        long result = db.insert(TABLE_USUARIOS, null, values);
        db.close();
        return result != -1;
    }

    // Método para verificar login
    public int loginUser(String nombreUsuario, String contrasena) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, new String[]{COLUMN_ID_USUARIO, COLUMN_SALT},
                COLUMN_NOMBRE_USUARIO + "=?", new String[]{nombreUsuario}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_USUARIO));
            String salt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SALT));
            String hashedPassword = hashPassword(contrasena, salt);

            Cursor cursor2 = db.query(TABLE_USUARIOS, new String[]{COLUMN_CONTRASENA},
                    COLUMN_ID_USUARIO + "=?", new String[]{String.valueOf(idUsuario)}, null, null, null);

            if (cursor2 != null && cursor2.moveToFirst()) {
                String storedHash = cursor2.getString(cursor2.getColumnIndexOrThrow(COLUMN_CONTRASENA));
                cursor2.close();
                cursor.close();
                db.close();
                if (hashedPassword.equals(storedHash)) {
                    return idUsuario;
                }
            }
            if (cursor2 != null) cursor2.close();
        }
        if (cursor != null) cursor.close();
        db.close();
        return -1;
    }

    // Método para insertar una nota
    public boolean insertNota(int idUsuario, String titulo, String contenido) {
        String encryptedTitulo = encryptText(titulo);
        String encryptedContenido = encryptText(contenido);
        if (encryptedTitulo == null || encryptedContenido == null) {
            return false;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, encryptedTitulo);
        values.put(COLUMN_CONTENIDO, encryptedContenido);
        values.put(COLUMN_ID_USUARIO_FK, idUsuario);

        long result = db.insert(TABLE_NOTAS, null, values);
        db.close();
        return result != -1;
    }

    // Método para actualizar una nota
    public boolean updateNota(int idNota, String titulo, String contenido) {
        String encryptedTitulo = encryptText(titulo);
        String encryptedContenido = encryptText(contenido);
        if (encryptedTitulo == null || encryptedContenido == null) {
            return false;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, encryptedTitulo);
        values.put(COLUMN_CONTENIDO, encryptedContenido);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        values.put(COLUMN_FECHA_MODIFICACION, sdf.format(new Date()));

        int result = db.update(TABLE_NOTAS, values, COLUMN_ID_NOTA + "=?", new String[]{String.valueOf(idNota)});
        db.close();
        return result > 0;
    }

    // Método para eliminar una nota
    public boolean deleteNota(int idNota) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NOTAS, COLUMN_ID_NOTA + "=?", new String[]{String.valueOf(idNota)});
        db.close();
        return result > 0;
    }

    // Método para obtener todas las notas de un usuario
    public List<Nota> getNotasByUsuario(int idUsuario) {
        List<Nota> notas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTAS, null, COLUMN_ID_USUARIO_FK + "=?",
                new String[]{String.valueOf(idUsuario)}, null, null, COLUMN_FECHA_MODIFICACION + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idNota = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_NOTA));
                String titulo = decryptText(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITULO)));
                String contenido = decryptText(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENIDO)));
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA_MODIFICACION));
                notas.add(new Nota(idNota, titulo, contenido, fecha));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return notas;
    }

    // Método para obtener una nota por ID
    public Nota getNotaById(int idNota) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTAS, null, COLUMN_ID_NOTA + "=?",
                new String[]{String.valueOf(idNota)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String titulo = decryptText(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITULO)));
            String contenido = decryptText(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENIDO)));
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA_MODIFICACION));
            cursor.close();
            db.close();
            return new Nota(idNota, titulo, contenido, fecha);
        }
        if (cursor != null) cursor.close();
        db.close();
        return null;
    }

    // Método para verificar si un usuario existe
    public boolean userExists(String nombreUsuario) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, new String[]{COLUMN_ID_USUARIO},
                COLUMN_NOMBRE_USUARIO + "=?", new String[]{nombreUsuario}, null, null, null);
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    // Cifra un texto con una clave AES/GCM guardada en Android Keystore.
    // Devuelve null si no se pudo cifrar para que el llamador no guarde texto plano.
    private String encryptText(String plainText) {
        if (plainText == null) return null;
        try {
            SecretKey key = getOrCreateEncryptionKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            // Android Keystore exige que el IV lo genere el propio Cipher.
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            if (iv == null || iv.length != IV_LENGTH) {
                Log.e(TAG, "IV inesperado al cifrar: " + (iv == null ? "null" : iv.length));
                return null;
            }
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            return ENCRYPTED_PREFIX + java.util.Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            Log.e(TAG, "Error al cifrar la nota", e);
            return null;
        }
    }

    // Descifra un texto cifrado con encryptText.
    // Las notas viejas en texto plano no tienen prefijo y se devuelven tal cual.
    private String decryptText(String storedText) {
        if (storedText == null) return null;
        if (!storedText.startsWith(ENCRYPTED_PREFIX)) {
            return storedText;
        }
        try {
            byte[] combined = java.util.Base64.getDecoder().decode(
                    storedText.substring(ENCRYPTED_PREFIX.length()));
            if (combined.length <= IV_LENGTH) return storedText;
            SecretKey key = getOrCreateEncryptionKey();
            byte[] iv = Arrays.copyOfRange(combined, 0, IV_LENGTH);
            byte[] encrypted = Arrays.copyOfRange(combined, IV_LENGTH, combined.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e(TAG, "Error al descifrar la nota", e);
            return storedText;
        }
    }

    private SecretKey getOrCreateEncryptionKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
        keyStore.load(null);
        KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
        if (entry instanceof KeyStore.SecretKeyEntry) {
            return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        }
        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        keyGenerator.init(new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        // KeyGenerator guarda la clave en Android Keystore automáticamente.
        return keyGenerator.generateKey();
    }

    // Método para generar salt
    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.encodeToString(salt, Base64.DEFAULT);
    }

    // Método para hashear contraseña con salt
    private String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.decode(salt, Base64.DEFAULT));
            byte[] hashedPassword = md.digest(password.getBytes());
            return Base64.encodeToString(hashedPassword, Base64.DEFAULT);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}
