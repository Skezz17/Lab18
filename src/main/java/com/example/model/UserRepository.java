package com.example.model;
import java.sql.*; import java.util.*;
public class UserRepository implements AutoCloseable {
 private final Connection c;
 public UserRepository(String path)throws SQLException{c=DriverManager.getConnection("jdbc:sqlite:"+path);try(Statement s=c.createStatement()){s.execute("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,email TEXT NOT NULL COLLATE NOCASE UNIQUE)");}}
 public List<User> getUsers()throws SQLException{List<User> a=new ArrayList<>();try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id,name,email FROM users ORDER BY id")){while(r.next())a.add(new User(r.getInt("id"),r.getString("name"),r.getString("email")));}return a;}
 public boolean exists(String email)throws SQLException{try(PreparedStatement p=c.prepareStatement("SELECT 1 FROM users WHERE lower(trim(email))=lower(trim(?)) LIMIT 1")){p.setString(1,email.trim());try(ResultSet r=p.executeQuery()){return r.next();}}}
 public void add(User u)throws SQLException{try(PreparedStatement p=c.prepareStatement("INSERT INTO users(name,email) VALUES(?,?)")){p.setString(1,u.getName().trim());p.setString(2,u.getEmail().trim());p.executeUpdate();}}
 public int addBatch(List<User> list)throws SQLException{boolean old=c.getAutoCommit();c.setAutoCommit(false);int n=0;try{for(User u:list){add(u);n++;}c.commit();return n;}catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(old);}}
 public void close()throws SQLException{c.close();}
}