package com.rodrigoangeloni.simplesnotas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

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
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, titulo);
        values.put(COLUMN_CONTENIDO, contenido);
        values.put(COLUMN_ID_USUARIO_FK, idUsuario);

        long result = db.insert(TABLE_NOTAS, null, values);
        db.close();
        return result != -1;
    }

    // Método para actualizar una nota
    public boolean updateNota(int idNota, String titulo, String contenido) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, titulo);
        values.put(COLUMN_CONTENIDO, contenido);
        values.put(COLUMN_FECHA_MODIFICACION, "CURRENT_TIMESTAMP");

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
                String titulo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITULO));
                String contenido = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENIDO));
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
            String titulo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITULO));
            String contenido = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENIDO));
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

    // Clase Nota para representar una nota
    public static class Nota {
        private int id;
        private String titulo;
        private String contenido;
        private String fechaModificacion;

        public Nota(int id, String titulo, String contenido, String fechaModificacion) {
            this.id = id;
            this.titulo = titulo;
            this.contenido = contenido;
            this.fechaModificacion = fechaModificacion;
        }

        public int getId() { return id; }
        public String getTitulo() { return titulo; }
        public String getContenido() { return contenido; }
        public String getFechaModificacion() { return fechaModificacion; }
    }
}
