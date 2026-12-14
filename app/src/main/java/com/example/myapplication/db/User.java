package com.example.myapplication.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class User {

    @PrimaryKey(autoGenerate = true)
    public int userID;

    @ColumnInfo(name="username")
    public String username;

   @ColumnInfo(name="passwordHash")
    public byte[] passwordHash;

   @ColumnInfo(name="salt")
    public byte[] salt;

}
