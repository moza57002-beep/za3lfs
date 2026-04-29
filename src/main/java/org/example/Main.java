package org.example;

import javafx.application.Application;
import org.example.Views.MainApp;
import org.example.database.DatabaseInitializer;
import org.example.Repositories.SQLiteRepository;
public class Main {
    public static void main(String[] args) {
        DatabaseInitializer.initialize();
        SQLiteRepository repository = new SQLiteRepository();
        repository.handleJournaling();
        Application.launch(MainApp.class, args);
    }
}