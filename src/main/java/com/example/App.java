package com.example;
import com.example.model.UserRepository; import com.example.view.MainView; import com.example.viewmodel.MainViewModel; import javafx.application.Application; import javafx.scene.control.Alert; import javafx.stage.Stage; import java.sql.SQLException;
public class App extends Application {
 private MainViewModel vm;
 public void start(Stage stage){try{vm=new MainViewModel(new UserRepository("users.db"));MainView view=new MainView(vm);stage.setTitle("JavaFX + SQLite + JSON + MVVM");stage.setScene(view.createScene(stage));stage.show();stage.setOnCloseRequest(e->{try{vm.close();}catch(SQLException ex){ex.printStackTrace();}});}catch(Exception ex){Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle("Ошибка запуска");a.setHeaderText("Приложение не запущено");a.setContentText(ex.getMessage());a.showAndWait();}}
 public static void main(String[] args){launch(args);}
}