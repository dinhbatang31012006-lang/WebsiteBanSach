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
    AdminData(){
        categories.put(1,new Category(1,"Công nghệ thông tin","Sách lập trình, phần mềm, cơ sở dữ liệu và công nghệ"));
        categories.put(2,new Category(2,"Kinh tế - Kinh doanh","Sách kinh tế, tài chính và quản trị doanh nghiệp"));
        categories.put(3,new Category(3,"Kỹ năng sống","Sách phát triển bản thân và kỹ năng giao tiếp"));
        categories.put(4,new Category(4,"Văn học","Tác phẩm văn học Việt Nam và nước ngoài"));
        categories.put(5,new Category(5,"Tiểu thuyết","Tiểu thuyết tình cảm, hiện đại và kinh điển"));
        categories.put(6,new Category(6,"Khoa học","Sách khoa học tự nhiên và khám phá"));
        categories.put(7,new Category(7,"Lịch sử","Sách lịch sử Việt Nam và thế giới"));
        categories.put(8,new Category(8,"Ngoại ngữ","Sách học tiếng Anh và các ngoại ngữ khác"));
        categories.put(9,new Category(9,"Thiếu nhi","Truyện tranh và sách dành cho thiếu nhi"));
        categories.put(10,new Category(10,"Tâm lý học","Sách tâm lý và hành vi con người"));
        categories.put(11,new Category(11,"Giáo dục","Sách học tập và giáo trình"));
        categories.put(12,new Category(12,"Trinh thám","Truyện trinh thám và phá án"));
        publishers.put(1,"NXB Trẻ");
        publishers.put(2,"NXB Kim Đồng");
        publishers.put(3,"NXB Giáo Dục Việt Nam");
        publishers.put(4,"NXB Tổng hợp TP.HCM");
        publishers.put(5,"NXB Lao Động");
        publishers.put(6,"NXB Thế Giới");
        publishers.put(7,"NXB Văn Học");
        publishers.put(8,"NXB Bách Khoa Hà Nội");
        authors.put(1,"Nguyễn Nhật Ánh");
        authors.put(2,"Nam Cao");
        authors.put(3,"Nguyễn Du");
        authors.put(4,"Nguyễn Ngọc Thạch");
        authors.put(5,"Nguyễn Văn Hiệu");
        authors.put(6,"Robert C. Martin");
        authors.put(7,"Andrew Hunt");
        authors.put(8,"Robert T. Kiyosaki");
        authors.put(9,"Dale Carnegie");
        authors.put(10,"Paulo Coelho");
        authors.put(11,"Haruki Murakami");
        authors.put(12,"J.K. Rowling");
        authors.put(13,"Agatha Christie");
        authors.put(14,"Adam Grant");
        authors.put(15,"Yuval Noah Harari");
        authors.put(16,"Daniel Kahneman");
        authors.put(17,"Stephen Hawking");
        authors.put(18,"Tô Hoài");
        bookAuthors.computeIfAbsent(1,k->new LinkedHashSet<>()).add(5);
        bookAuthors.computeIfAbsent(2,k->new LinkedHashSet<>()).add(5);
        bookAuthors.computeIfAbsent(3,k->new LinkedHashSet<>()).add(5);
        bookAuthors.computeIfAbsent(4,k->new LinkedHashSet<>()).add(6);
        bookAuthors.computeIfAbsent(5,k->new LinkedHashSet<>()).add(7);
        bookAuthors.computeIfAbsent(6,k->new LinkedHashSet<>()).add(8);
        bookAuthors.computeIfAbsent(7,k->new LinkedHashSet<>()).add(9);
        bookAuthors.computeIfAbsent(8,k->new LinkedHashSet<>()).add(16);
        bookAuthors.computeIfAbsent(9,k->new LinkedHashSet<>()).add(10);
        bookAuthors.computeIfAbsent(10,k->new LinkedHashSet<>()).add(9);
        bookAuthors.computeIfAbsent(11,k->new LinkedHashSet<>()).add(9);
        bookAuthors.computeIfAbsent(12,k->new LinkedHashSet<>()).add(2);
        bookAuthors.computeIfAbsent(13,k->new LinkedHashSet<>()).add(3);
        bookAuthors.computeIfAbsent(14,k->new LinkedHashSet<>()).add(1);
        bookAuthors.computeIfAbsent(15,k->new LinkedHashSet<>()).add(11);
        bookAuthors.computeIfAbsent(16,k->new LinkedHashSet<>()).add(12);
        bookAuthors.computeIfAbsent(17,k->new LinkedHashSet<>()).add(15);
        bookAuthors.computeIfAbsent(18,k->new LinkedHashSet<>()).add(17);
        bookAuthors.computeIfAbsent(19,k->new LinkedHashSet<>()).add(3);
        bookAuthors.computeIfAbsent(20,k->new LinkedHashSet<>()).add(15);
        bookAuthors.computeIfAbsent(21,k->new LinkedHashSet<>()).add(7);
        bookAuthors.computeIfAbsent(22,k->new LinkedHashSet<>()).add(7);
        bookAuthors.computeIfAbsent(23,k->new LinkedHashSet<>()).add(18);
        bookAuthors.computeIfAbsent(24,k->new LinkedHashSet<>()).add(1);
        bookAuthors.computeIfAbsent(25,k->new LinkedHashSet<>()).add(14);
        bookAuthors.computeIfAbsent(26,k->new LinkedHashSet<>()).add(14);
        bookAuthors.computeIfAbsent(27,k->new LinkedHashSet<>()).add(9);
        bookAuthors.computeIfAbsent(28,k->new LinkedHashSet<>()).add(5);
        bookAuthors.computeIfAbsent(29,k->new LinkedHashSet<>()).add(13);
        bookAuthors.computeIfAbsent(30,k->new LinkedHashSet<>()).add(13);
        books.put(1,new Book(1,"Lập trình Java cơ bản",1,8,"BS000000000001",2023,new BigDecimal("125000"),30,"Giáo trình Java dành cho người mới bắt đầu.","images/java-co-ban.jpg",true));
        books.put(2,new Book(2,"Lập trình C++",1,8,"BS000000000002",2022,new BigDecimal("145000"),25,"Tìm hiểu ngôn ngữ lập trình C++.","images/c-plus-plus.jpg",true));
        books.put(3,new Book(3,"Cơ sở dữ liệu",1,3,"BS000000000003",2023,new BigDecimal("110000"),40,"Kiến thức về cơ sở dữ liệu và SQL.","images/co-so-du-lieu.jpg",true));
        books.put(4,new Book(4,"Clean Code",1,5,"BS000000000004",2021,new BigDecimal("250000"),15,"Các nguyên tắc viết mã nguồn sạch.","images/clean-code.jpg",true));
        books.put(5,new Book(5,"The Pragmatic Programmer",1,6,"BS000000000005",2020,new BigDecimal("280000"),12,"Kinh nghiệm và tư duy của lập trình viên chuyên nghiệp.","images/pragmatic-programmer.jpg",true));
        books.put(6,new Book(6,"Dạy con làm giàu",2,4,"BS000000000006",2022,new BigDecimal("150000"),35,"Kiến thức tài chính cá nhân.","images/day-con-lam-giau.jpg",true));
        books.put(7,new Book(7,"Đắc nhân tâm",2,1,"BS000000000007",2021,new BigDecimal("86000"),50,"Nghệ thuật giao tiếp và ứng xử.","images/dac-nhan-tam.jpg",true));
        books.put(8,new Book(8,"Tư duy nhanh và chậm",2,5,"BS000000000008",2020,new BigDecimal("190000"),20,"Khám phá cách con người tư duy và ra quyết định.","images/tu-duy-nhanh-cham.jpg",true));
        books.put(9,new Book(9,"Nhà giả kim",3,7,"BS000000000009",2022,new BigDecimal("79000"),45,"Câu chuyện về hành trình theo đuổi ước mơ.","images/nha-gia-kim.jpg",true));
        books.put(10,new Book(10,"Tuổi trẻ đáng giá bao nhiêu",3,1,"BS000000000010",2023,new BigDecimal("90000"),32,"Những bài học dành cho người trẻ.","images/tuoi-tre-dang-gia.jpg",true));
        books.put(11,new Book(11,"Đời ngắn đừng ngủ dài",3,4,"BS000000000011",2022,new BigDecimal("85000"),28,"Những suy ngẫm về cuộc sống.","images/doi-ngan-dung-ngu-dai.jpg",true));
        books.put(12,new Book(12,"Chí Phèo",4,7,"BS000000000012",2020,new BigDecimal("65000"),40,"Tác phẩm văn học hiện thực nổi tiếng của Nam Cao.","images/chi-pheo.jpg",true));
        books.put(13,new Book(13,"Truyện Kiều",4,7,"BS000000000013",2021,new BigDecimal("75000"),35,"Tác phẩm kinh điển của Nguyễn Du.","images/truyen-kieu.jpg",true));
        books.put(14,new Book(14,"Mắt biếc",4,1,"BS000000000014",2022,new BigDecimal("110000"),25,"Tác phẩm nổi tiếng của Nguyễn Nhật Ánh.","images/mat-biec.jpg",true));
        books.put(15,new Book(15,"Rừng Na Uy",5,7,"BS000000000015",2021,new BigDecimal("145000"),18,"Tiểu thuyết nổi tiếng của Haruki Murakami.","images/rung-na-uy.jpg",true));
        books.put(16,new Book(16,"Harry Potter và Hòn đá Phù thủy",5,2,"BS000000000016",2022,new BigDecimal("180000"),22,"Tập đầu tiên trong bộ truyện Harry Potter.","images/harry-potter.jpg",true));
        books.put(17,new Book(17,"Sapiens: Lược sử loài người",6,6,"BS000000000017",2021,new BigDecimal("220000"),20,"Khám phá lịch sử phát triển của loài người.","images/sapiens.jpg",true));
        books.put(18,new Book(18,"Lược sử thời gian",6,6,"BS000000000018",2020,new BigDecimal("160000"),15,"Khám phá vũ trụ và các quy luật vật lý.","images/luoc-su-thoi-gian.jpg",true));
        books.put(19,new Book(19,"Việt Nam sử lược",7,4,"BS000000000019",2022,new BigDecimal("135000"),18,"Tổng quan lịch sử Việt Nam.","images/viet-nam-su-luoc.jpg",true));
        books.put(20,new Book(20,"Lịch sử thế giới",7,5,"BS000000000020",2021,new BigDecimal("175000"),12,"Các giai đoạn lịch sử thế giới.","images/lich-su-the-gioi.jpg",true));
        books.put(21,new Book(21,"English Grammar in Use",8,6,"BS000000000021",2023,new BigDecimal("195000"),30,"Sách học ngữ pháp tiếng Anh.","images/english-grammar.jpg",true));
        books.put(22,new Book(22,"Vocabulary in Use",8,6,"BS000000000022",2022,new BigDecimal("180000"),25,"Sách nâng cao vốn từ vựng tiếng Anh.","images/vocabulary-in-use.jpg",true));
        books.put(23,new Book(23,"Dế Mèn phiêu lưu ký",9,2,"BS000000000023",2021,new BigDecimal("75000"),40,"Tác phẩm văn học thiếu nhi nổi tiếng.","images/de-men-phieu-luu-ky.jpg",true));
        books.put(24,new Book(24,"Cho tôi xin một vé đi tuổi thơ",9,1,"BS000000000024",2022,new BigDecimal("95000"),30,"Tác phẩm của Nguyễn Nhật Ánh.","images/ve-di-tuoi-tho.jpg",true));
        books.put(25,new Book(25,"Tư duy ngược",10,5,"BS000000000025",2023,new BigDecimal("120000"),20,"Khám phá cách nhìn nhận vấn đề theo hướng khác.","images/tu-duy-nguoc.jpg",true));
        books.put(26,new Book(26,"Originals",10,6,"BS000000000026",2021,new BigDecimal("170000"),15,"Tìm hiểu tư duy sáng tạo và đổi mới.","images/originals.jpg",true));
        books.put(27,new Book(27,"Phương pháp học tập hiệu quả",11,3,"BS000000000027",2022,new BigDecimal("95000"),35,"Phương pháp tổ chức và nâng cao hiệu quả học tập.","images/phuong-phap-hoc-tap.jpg",true));
        books.put(28,new Book(28,"Toán học cơ bản",11,3,"BS000000000028",2023,new BigDecimal("80000"),40,"Kiến thức toán học cơ bản.","images/toan-hoc-co-ban.jpg",true));
        books.put(29,new Book(29,"Án mạng trên chuyến tàu tốc hành phương Đông",12,7,"BS000000000029",2021,new BigDecimal("115000"),20,"Tác phẩm trinh thám nổi tiếng của Agatha Christie.","images/an-mang-tau-toc-hanh.jpg",true));
        books.put(30,new Book(30,"Và rồi chẳng còn ai",12,7,"BS000000000030",2022,new BigDecimal("125000"),18,"Tiểu thuyết trinh thám kinh điển.","images/va-roi-chang-con-ai.jpg",true));
        customers.put(1,new Customer(1,2,"Nguyễn Văn An","an@gmail.com","0912345678","Hà Nội","2003-05-12","Nam"));
        customers.put(2,new Customer(2,3,"Trần Thị Bình","binh@gmail.com","0923456789","Hải Phòng","2002-08-20","Nữ"));
        customers.put(3,new Customer(3,4,"Lê Văn Cường","cuong@gmail.com","0934567890","Hải Dương","2004-01-15","Nam"));
        customers.put(4,new Customer(4,5,"Phạm Thị Dung","dung@gmail.com","0945678901","Quảng Ninh","2003-11-25","Nữ"));
        customers.put(5,new Customer(5,6,"Hoàng Văn Đức","duc@gmail.com","0956789012","Hà Nội","2002-03-10","Nam"));
        accounts.put(1,new Account(1,"admin","Admin",true));
        accounts.put(2,new Account(2,"khachhang01","KhachHang",true));
        accounts.put(3,new Account(3,"khachhang02","KhachHang",true));
        accounts.put(4,new Account(4,"khachhang03","KhachHang",true));
        accounts.put(5,new Account(5,"khachhang04","KhachHang",true));
        accounts.put(6,new Account(6,"khachhang05","KhachHang",true));
        orders.put(1,new Order(1,1,LocalDate.now().minusDays(4),"Hà Nội","0912345678",new BigDecimal("375000"),"Tiền mặt","Hoàn thành"));
        orders.put(2,new Order(2,2,LocalDate.now().minusDays(4),"Hải Phòng","0923456789",new BigDecimal("326000"),"Chuyển khoản","Hoàn thành"));
        orders.put(3,new Order(3,3,LocalDate.now().minusDays(3),"Hải Dương","0934567890",new BigDecimal("440000"),"Tiền mặt","Đang giao"));
        orders.put(4,new Order(4,4,LocalDate.now().minusDays(3),"Quảng Ninh","0945678901",new BigDecimal("360000"),"Chuyển khoản","Đã xác nhận"));
        orders.put(5,new Order(5,5,LocalDate.now().minusDays(2),"Hà Nội","0956789012",new BigDecimal("250000"),"Tiền mặt","Chờ xác nhận"));
        orders.put(6,new Order(6,1,LocalDate.now().minusDays(2),"Hà Nội","0912345678",new BigDecimal("280000"),"Chuyển khoản","Hoàn thành"));
        orders.put(7,new Order(7,2,LocalDate.now().minusDays(1),"Hải Phòng","0923456789",new BigDecimal("225000"),"Tiền mặt","Đang giao"));
        orders.put(8,new Order(8,3,LocalDate.now().minusDays(1),"Hải Dương","0934567890",new BigDecimal("395000"),"Chuyển khoản","Chờ xác nhận"));
        orders.put(9,new Order(9,4,LocalDate.now().minusDays(0),"Quảng Ninh","0945678901",new BigDecimal("270000"),"Tiền mặt","Đã hủy"));
        orders.put(10,new Order(10,5,LocalDate.now().minusDays(0),"Hà Nội","0956789012",new BigDecimal("340000"),"Chuyển khoản","Hoàn thành"));
        orderLines.add(new Line(1,1,2,new BigDecimal("125000")));
        orderLines.add(new Line(1,9,1,new BigDecimal("125000")));
        orderLines.add(new Line(2,7,2,new BigDecimal("86000")));
        orderLines.add(new Line(2,14,1,new BigDecimal("154000")));
        orderLines.add(new Line(3,3,2,new BigDecimal("110000")));
        orderLines.add(new Line(3,17,1,new BigDecimal("220000")));
        orderLines.add(new Line(4,10,2,new BigDecimal("90000")));
        orderLines.add(new Line(4,11,2,new BigDecimal("90000")));
        orderLines.add(new Line(5,12,2,new BigDecimal("65000")));
        orderLines.add(new Line(5,23,1,new BigDecimal("120000")));
        orderLines.add(new Line(6,5,1,new BigDecimal("280000")));
        orderLines.add(new Line(7,24,1,new BigDecimal("95000")));
        orderLines.add(new Line(7,21,1,new BigDecimal("130000")));
        orderLines.add(new Line(8,4,1,new BigDecimal("250000")));
        orderLines.add(new Line(8,2,1,new BigDecimal("145000")));
        orderLines.add(new Line(9,15,1,new BigDecimal("145000")));
        orderLines.add(new Line(9,16,1,new BigDecimal("125000")));
        orderLines.add(new Line(10,6,1,new BigDecimal("150000")));
        orderLines.add(new Line(10,18,1,new BigDecimal("190000")));
        nextBookId=books.size()+1; nextCategoryId=categories.size()+1;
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
