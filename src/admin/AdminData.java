package admin;

import java.util.*;
import java.time.LocalDate;
import java.math.BigDecimal;

// Du lieu demo lay tu script WebsiteBanSach.sql. Khong ket noi CSDL.
final class AdminData {
    final Map<Integer,Book> books = new LinkedHashMap<>();
    final Map<Integer,Category> categories = new LinkedHashMap<>();
    final Map<Integer,String> authors = new LinkedHashMap<>();
    final Map<Integer,Set<Integer>> bookAuthors = new LinkedHashMap<>();
    final Map<Integer,String> publishers = new LinkedHashMap<>();
    final Map<Integer,Customer> customers = new LinkedHashMap<>();
    final Map<Integer,Account> accounts = new LinkedHashMap<>();
    final Map<Integer,Order> orders = new LinkedHashMap<>();
    final List<Line> orderLines = new ArrayList<>();
    int nextBookId, nextCategoryId;
    static class Book {
        int id, category,publisher,year,stock; String name,isbn,description,image; BigDecimal price; boolean active;
        Book(int id,String name,int category,int publisher,String isbn,int year,BigDecimal price,int stock,String description,String image,boolean active){
            this.id=id;this.name=name;this.category=category;this.publisher=publisher;this.isbn=isbn;this.year=year;this.price=price;this.stock=stock;this.description=description;this.image=image;this.active=active;
        }
    }
    static class Category {
        int id;String name,description;
        Category(int id,String name,String description){this.id=id;this.name=name;this.description=description;}
    }
    static class Customer {
        int id,account;String name,email,phone,address,birth,gender;
        Customer(int id,int account,String name,String email,String phone,String address,String birth,String gender){this.id=id;this.account=account;this.name=name;this.email=email;this.phone=phone;this.address=address;this.birth=birth;this.gender=gender;}
    }
    static class Account {
        int id;String username,role;boolean active;
        Account(int id,String username,String role,boolean active){this.id=id;this.username=username;this.role=role;this.active=active;}
    }
    static class Order {
        int id,customer;LocalDate date;String address,phone,payment,status;BigDecimal total;
        Order(int id,int customer,LocalDate date,String address,String phone,BigDecimal total,String payment,String status){this.id=id;this.customer=customer;this.date=date;this.address=address;this.phone=phone;this.total=total;this.payment=payment;this.status=status;}
    }
    record Line(int order,int book,int quantity,BigDecimal price) {}
    AdminData() {
    // Dữ liệu được tải từ SQL Server
    // thông qua các class DAO.
}
    String authorNames(int book){return bookAuthors.getOrDefault(book,Set.of()).stream().map(authors::get).filter(Objects::nonNull).reduce((a,b)->a+"; "+b).orElse("");}
    Set<Integer> parseAuthors(String value){
        Set<Integer> result=new LinkedHashSet<>();
        if(value.isBlank())return result;
        for(String name:value.split(";")){
            int id=authors.entrySet().stream().filter(e->e.getValue().equalsIgnoreCase(name.trim())).mapToInt(Map.Entry::getKey).findFirst().orElse(0);
            if(id==0)throw new IllegalArgumentException("Tác giả chưa có trong CSDL: "+name.trim());
            result.add(id);
        }
        return result;
    }
    String categoryName(int id){Category c=categories.get(id);return c==null?"":c.name;}
    String publisherName(int id){return publishers.getOrDefault(id,"Không chọn");}
    String customerName(int id){Customer c=customers.get(id);return c==null?"":c.name;}
    String[] categoryNames(){return categories.values().stream().map(c->c.name).toArray(String[]::new);}
    String[] publisherNames(){List<String> l=new ArrayList<>();l.add("Không chọn");l.addAll(publishers.values());return l.toArray(String[]::new);}
    int categoryId(String name){return categories.values().stream().filter(c->c.name.equals(name)).mapToInt(c->c.id).findFirst().orElse(0);}
    int publisherId(String name){return publishers.entrySet().stream().filter(e->e.getValue().equals(name)).mapToInt(Map.Entry::getKey).findFirst().orElse(0);}
    List<Order> completed(LocalDate from,LocalDate to){return orders.values().stream().filter(o->o.status.equals("Hoàn thành")&&(from==null||!o.date.isBefore(from))&&(to==null||!o.date.isAfter(to))).toList();}
    BigDecimal revenue(LocalDate from,LocalDate to){return completed(from,to).stream().map(o->o.total).reduce(BigDecimal.ZERO,BigDecimal::add);}
    Object[][] details(int order){return orderLines.stream().filter(l->l.order==order).map(l->new Object[]{books.get(l.book).name,l.quantity,l.price,l.price.multiply(BigDecimal.valueOf(l.quantity))}).toArray(Object[][]::new);}
}
