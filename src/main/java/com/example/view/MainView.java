package com.example.view;
import com.example.model.User; import com.example.viewmodel.*; import javafx.geometry.*; import javafx.scene.Scene; import javafx.scene.control.*; import javafx.scene.layout.*; import javafx.stage.*; import java.io.File; import java.nio.file.*;
public class MainView {
 private final MainViewModel vm; private final ListView<User> list=new ListView<>(); private final TextField name=new TextField(),email=new TextField(); private final Label status=new Label("Готово.");
 public MainView(MainViewModel vm){this.vm=vm;}
 public Scene createScene(Window owner){
  list.setItems(vm.getUsers());list.setPlaceholder(new Label("Пользователей пока нет"));name.setPromptText("Имя");email.setPromptText("Email");
  Button add=new Button("Добавить");add.setOnAction(e->addUser());
  Button imp=new Button("Импортировать из JSON");imp.setOnAction(e->importJson(owner));
  Button exp=new Button("Экспортировать в JSON");exp.setOnAction(e->exportJson(owner));
  HBox row=new HBox(8,name,email,add);row.setAlignment(Pos.CENTER);HBox actions=new HBox(10,imp,exp);
  Label title=new Label("Список пользователей");title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
  VBox root=new VBox(12,title,row,actions,list,status);root.setPadding(new Insets(18));root.setStyle("-fx-background-color: #f5f7fa;");VBox.setVgrow(list,Priority.ALWAYS);
  return new Scene(root,760,500);
 }
 private void addUser(){try{vm.addUser(name.getText(),email.getText());name.clear();email.clear();status.setText("Пользователь добавлен.");}catch(Exception e){error("Не удалось добавить пользователя",e.getMessage());}}
 private void importJson(Window owner){FileChooser fc=new FileChooser();fc.setTitle("Выберите JSON-файл");fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON (*.json)","*.json"));File f=fc.showOpenDialog(owner);if(f==null)return;
  try{ImportReport r=vm.importJson(f.toPath());status.setText("Импорт: добавлено "+r.added+", отклонено "+r.rejected);Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle("Отчёт импорта");a.setHeaderText("Результат");a.setContentText(r.toString());a.getDialogPane().setMinWidth(400);a.showAndWait();}
  catch(Exception e){error("Импорт не выполнен",e.getMessage());}}
 private void exportJson(Window owner){FileChooser fc=new FileChooser();fc.setTitle("Сохранить пользователей");fc.setInitialFileName("export.json");fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON (*.json)","*.json"));File f=fc.showSaveDialog(owner);if(f==null)return;
  try{Path p=f.toPath();if(Files.exists(p)){Alert a=new Alert(Alert.AlertType.CONFIRMATION,"Заменить существующий файл "+f.getName()+"?");a.setHeaderText("Файл уже существует");if(a.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;}vm.exportJson(p);status.setText("Экспортировано записей: "+vm.getUsers().size());}
  catch(Exception e){error("Экспорт не выполнен",e.getMessage());}}
 private void error(String title,String message){status.setText(title+": "+message);Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle(title);a.setHeaderText(title);a.setContentText(message==null?"Неизвестная ошибка":message);a.showAndWait();}
}