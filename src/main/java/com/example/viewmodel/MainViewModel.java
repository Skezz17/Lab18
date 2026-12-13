package com.example.viewmodel;
import com.example.model.*; import com.google.gson.*; import com.google.gson.reflect.TypeToken; import javafx.collections.*;
import java.io.*; import java.lang.reflect.Type; import java.nio.charset.StandardCharsets; import java.nio.file.*; import java.sql.SQLException; import java.util.*;
public class MainViewModel implements AutoCloseable {
 private final UserRepository repo; private final Gson gson=new Gson(); private final ObservableList<User> users=FXCollections.observableArrayList();
 public MainViewModel(UserRepository repo)throws SQLException{this.repo=repo;refresh();}
 public ObservableList<User> getUsers(){return users;} public void refresh()throws SQLException{users.setAll(repo.getUsers());}
 private User validate(String name,String email){String n=name==null?"":name.trim(),e=email==null?"":email.trim();if(n.isEmpty())throw new IllegalArgumentException("Имя не должно быть пустым.");if(e.isEmpty())throw new IllegalArgumentException("Email не должен быть пустым.");return new User(0,n,e);}
 public void addUser(String name,String email)throws Exception{User u=validate(name,email);if(repo.exists(u.getEmail()))throw new IllegalArgumentException("Такой email уже существует.");repo.add(u);refresh();}
 public ImportReport importJson(Path path)throws Exception{
  String json=Files.readString(path,StandardCharsets.UTF_8); Type type=new TypeToken<List<User>>(){}.getType(); List<User> input;
  try{input=gson.fromJson(json,type);}catch(JsonParseException e){throw new IllegalArgumentException("Некорректный JSON: "+e.getMessage());}
  if(input==null)throw new IllegalArgumentException("JSON должен содержать массив объектов.");
  ImportReport report=new ImportReport();List<User> accepted=new ArrayList<>();Set<String> seen=new HashSet<>();
  for(int i=0;i<input.size();i++){User u=input.get(i);String tag="Запись "+(i+1)+": ";
   if(u==null){report.reject(tag+"пустой объект.");continue;}
   User v;try{v=validate(u.getName(),u.getEmail());}catch(IllegalArgumentException ex){report.reject(tag+ex.getMessage());continue;}
   String key=v.getEmail().toLowerCase(Locale.ROOT);
   if(!seen.add(key)){report.reject(tag+"повтор email в файле.");continue;}
   if(repo.exists(v.getEmail())){report.reject(tag+"email уже есть в базе.");continue;}
   accepted.add(new User(0,v.getName(),v.getEmail())); // id из JSON не переносим
  }
  try{report.added=repo.addBatch(accepted);}catch(SQLException e){throw new SQLException("Ошибка базы; транзакция отменена целиком: "+e.getMessage(),e);}
  refresh();return report;
 }
 public void exportJson(Path path)throws Exception{Files.writeString(path,gson.toJson(repo.getUsers()),StandardCharsets.UTF_8);}
 public void close()throws SQLException{repo.close();}
}