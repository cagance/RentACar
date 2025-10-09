package ui;

import java.util.*;

import dao.ReservationDao;
import dao.UserDao;
import dao.VehicleDao;
import entities.Reservation;
import entities.User;
import entities.Vehicle;
import enums.CustomerType;
import enums.UserRole;
import enums.VehicleType;
import util.ErrorMessages;
import util.PasswordHashing;
import util.Session;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UserUI {
    private static final Scanner scanner = new Scanner(System.in);
    public static void ui(){
        System.out.println();
        while (true){
            System.out.println("1 - Kullanıcı Kaydı");
            System.out.println("2 - Giriş");
            System.out.println("0 - Çıkış");
            System.out.print("Seçiminiz:");
            String choice = scanner.nextLine();

            switch (choice){
                case "1":
                    createUser();
                    break;
                case "2":
                    loginUser();
                    break;
                case "0":
                    return;
                default:
                    System.out.println(ErrorMessages.INVALID_INPUT);
                    break;
            }
        }
    }

    public static void createUser(){
        System.out.println();
        System.out.print("Ad:");
        String firstName = scanner.nextLine();
        System.out.print("Soyad:");
        String lastName = scanner.nextLine();
        System.out.print("email");
        String email = scanner.nextLine();
        System.out.print("şifre");
        String password = scanner.nextLine();
        System.out.print("yaş:");
        int age = Integer.parseInt(scanner.nextLine());
        System.out.println("1 - Kurumsal");
        System.out.println("2 - Bireysel");
        System.out.print("Seçiminiz:");
        String customerTypeInput = scanner.nextLine();
        CustomerType customerType = null;
        switch (customerTypeInput){
            case "1":
                customerType = CustomerType.INSTITUTIONAL;
                break;
            case "2":
                customerType = CustomerType.INDIVIDUAL;
                break;
            default:
                System.out.println(ErrorMessages.INVALID_INPUT);
                break;
        }

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(PasswordHashing.hash(password));
        user.setAge(age);
        user.setCustomerType(customerType);
        user.setUserRole(UserRole.CUSTOMER);

        UserDao userDao = new UserDao();
        try {
            userDao.create(user);
        } catch (SQLException e) {
            System.out.println(ErrorMessages.DONT_INSERT);
            return;
        }
        System.out.println("Kullanıcı Kaydedildi!");
    }


    public static void loginUser(){
        System.out.println();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("şifre: ");
        String password = scanner.nextLine();

        UserDao userDao = new UserDao();

        try {
            User user = userDao.getByEmail(email);
            if (user == null){
                System.out.println("Veri Bulunamadı!");
                return;
            }

            String hashPass = PasswordHashing.hash(password);

            if (!hashPass.equals(user.getPassword())){
                System.out.println("Email veya şifre hatalı!");
                return;
            }

            System.out.println("Giriş İşlemi Başarılı!");

            Session.setId(user.getId());

            switch (user.getUserRole()){
                case UserRole.ADMIN -> adminUI();
                //Todo - Customer işlemleri
                case UserRole.CUSTOMER -> customerUI();
            }

        } catch (SQLException e) {
            System.out.println("Veri Bulunamdı!");
        }
    }

    private static void customerUI() {
        while (true){
            System.out.println();
            System.out.println("1- Araç Listele");
            System.out.println("2- Araç Kirala");
            System.out.println("3- Rezervasyonlarım");
            System.out.println("4- Geçmiş Rezervasyonlarım");
            System.out.println("5- Rezervasyon İptali");
            System.out.println("0 - Çıkış");
            String choice = scanner.nextLine();

            switch (choice){
                case "1":
                    listVehicle();
                    break;
                case "2":
                    rentVehicle();
                    break;
                case "3":
                    listActiveReservations();
                    break;
                case "4":
                    listPastReservations();
                    break;
                case "5":
                    cancelReservation();
                    break;
                default:
                    System.out.println(ErrorMessages.INVALID_INPUT);
                    break;
            }
        }

    }

    private static void cancelReservation() {
        System.out.println();
        System.out.println("İptal etmek istediğiniz reservasyon id'si giriniz: ");
        int id = Integer.parseInt(scanner.nextLine());
        if (id<1){
            System.out.println("Geçersiz Id!");
            return;
        }

        ReservationDao reservationDao = new ReservationDao();
        try {
            reservationDao.cancelReservation(id);
        } catch (SQLException e) {
            System.out.println("Veri Kaydedilemedi!");
        }
    }

    private static void listPastReservations() {
        ReservationDao reservationDao = new ReservationDao();
        try {
            List<Reservation> pastReservations = reservationDao.getAllPast(Session.getId());
            if (pastReservations.isEmpty()){
                System.out.println("Veri Bulunamadı!");
                return;
            }

            for (Reservation reservation : pastReservations){
                System.out.println(reservation);
            }
        } catch (SQLException e) {
            System.out.println("Veri Bulunamadı!");
        }
    }

    private static void listActiveReservations() {
        ReservationDao reservationDao = new ReservationDao();
        try {
            List<Reservation> allActive = reservationDao.getAllActive(Session.getId());

            if (allActive.isEmpty()){
                System.out.println("Veri Bulunamadı!");
                return;
            }

            for (Reservation reservation : allActive){
                System.out.println(reservation);
            }

        } catch (SQLException e) {
            System.out.println("Veri Bulunamadı!");
        }
    }

    private static void rentVehicle() {
        System.out.println("Kiralamak istediğiniz aracın id'sini giriniz!");
        int id = Integer.parseInt(scanner.nextLine());
        if (id<1){
            System.out.println("Geçersiz Id!");
            return;
        }

        LocalDateTime startDate = null;
        while (startDate == null){
            try {
                System.out.println();
                System.out.print("Rezervasyon Başlama Tarihi (yyyy-MM-dd HH:mm): ");
                String startDateString = scanner.nextLine();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                startDate = LocalDateTime.parse(startDateString, formatter);
            }catch (Exception e){
                System.out.println(ErrorMessages.INVALID_INPUT);
            }
        }

        LocalDateTime finishDate = null;
        while (finishDate == null){
            try {
                System.out.println();
                System.out.print("Rezervasyon Bitiş Tarihi (yyyy-MM-dd HH:mm): ");
                String startDateString = scanner.nextLine();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                finishDate = LocalDateTime.parse(startDateString, formatter);
            }catch (Exception e){
                System.out.println(ErrorMessages.INVALID_INPUT);
            }
        }

        float amount = 0;
        System.out.print("Ödenecek Miktarı Giriniz: ");
        amount = Float.parseFloat(scanner.nextLine());

        ReservationDao reservationDao = new ReservationDao();
        try {
            reservationDao.create(id, Session.getId(),startDate,finishDate,amount);
        } catch (SQLException e) {
            System.out.println(ErrorMessages.DONT_INSERT);
        }

    }


    private static void adminUI(){
        while (true){
            System.out.println();
            System.out.println("1- Araç Ekleme");
            System.out.println("2- Araç Silme");
            System.out.println("3- Araç Güncelleme");
            System.out.println("4 - Araç Listeleme");
            System.out.println("0- Çıkış");
            System.out.print("Seçminiz");
            String choice = scanner.nextLine();

            switch (choice){
                case "1":
                    addVehicle();
                    break;
                case "2":
                    deleteVehicle();
                    break;
                case "3":
                    updateVehicle();
                    break;
                case "4":
                    listVehicle();
                    break;
                case "0":
                    return;
                default:
                    System.out.println(ErrorMessages.INVALID_INPUT);
                    break;
            }
        }

    }

    private static void listVehicle() {
        System.out.println();
        VehicleDao vehicleDao = new VehicleDao();
        try {
            List<Vehicle> vehicles = vehicleDao.getAll();

            for (Vehicle vehicle : vehicles){
                System.out.println(vehicle);
            }

        } catch (SQLException e) {
            System.out.println("Veri Bulunmadı!");
        }
    }

    private static void updateVehicle() {
        System.out.println();
        System.out.print("Güncellemek istediğiniz aracın id'sini giriniz: ");
        int id = Integer.parseInt(scanner.nextLine());
        if (id<1){
            System.out.println("Id geçersiz!");
            return;
        }

        VehicleDao vehicleDao = new VehicleDao();
        try {
            Vehicle vehicle = vehicleDao.getById(id);
            if (vehicle == null){
                System.out.println("Araç Bulunamadı!");
                return;
            }

            System.out.print( vehicle.getBrand() +  " - Marka: ");
            vehicle.setBrand(scanner.nextLine());

            System.out.print(vehicle.getModel() + " - Model: ");
            vehicle.setModel(scanner.nextLine());

            System.out.print(vehicle.getCc() + " - CC: ");
            vehicle.setCc(Integer.parseInt(scanner.nextLine()));

            System.out.print(vehicle.getMaxRange() + " - Max. mesafe: ");
            vehicle.setMaxRange(Integer.parseInt(scanner.nextLine()));

            System.out.print(vehicle.getPrice() + " - Araç değeri: ");
            vehicle.setPrice(Float.parseFloat(scanner.nextLine()));

            System.out.print(vehicle.getHourlyPrice() +  " - Saatlik Ücret: ");
            vehicle.setHourlyPrice(Float.parseFloat(scanner.nextLine()));

            System.out.print(vehicle. getDailyPrice() + " - Günlük Ücret: ");
            vehicle.setDailyPrice(Float.parseFloat(scanner.nextLine()));

            System.out.print(vehicle. getWeeklyPrice() + " - Hafatalık Ücret: ");
            vehicle.setWeeklyPrice(Float.parseFloat(scanner.nextLine()));

            System.out.print(vehicle. getMonthlyPrice() + " - Aylık Ücret: ");
            vehicle.setMonthlyPrice(Float.parseFloat(scanner.nextLine()));


            System.out.println("1- Otomobil");
            System.out.println("2- Helikopter");
            System.out.println("3- Motosiklet");
            System.out.print( vehicle.getVehicleType() + " - Seçiminiz: ");
            String choiceVehicleType = scanner.nextLine();

            switch (choiceVehicleType){
                case "1":
                    vehicle.setVehicleType(VehicleType.CAR);
                    break;
                case "2":
                    vehicle.setVehicleType(VehicleType.HELICOPTER);
                    break;
                case "3":
                    vehicle.setVehicleType(VehicleType.MOTORCYCLE);
                    break;
                default:
                    System.out.println(ErrorMessages.INVALID_INPUT);
                    break;
            }

            try {
                vehicleDao.update(vehicle);
                System.out.println("Araç Güncellendi!");
            } catch (SQLException e) {
                System.out.println("Araç Güncellenemedi!");
                return;
            }
        } catch (SQLException e) {
            System.out.println("Araç Bulunamadı!");
            return;
        }



    }

    private static void deleteVehicle() {

        Scanner scanner = new Scanner(System.in);
        System.out.println("Silmek istediğiniz aracın id'sini giriniz: ");
        int id = Integer.parseInt(scanner.nextLine());
        VehicleDao vehicleDao = new VehicleDao();
        try {
            vehicleDao.delete(id);
            System.out.println("Araç Silindi!");
        } catch (SQLException e) {
            System.out.println("Araç Silinemedi!");
        }
    }


    private static void addVehicle(){
        System.out.println();

        System.out.print("Marka: ");
        String brand = scanner.nextLine();

        System.out.print("Model: ");
        String model = scanner.nextLine();

        System.out.print("CC: ");
        int cc = Integer.parseInt(scanner.nextLine());

        System.out.print("Max. mesafe: ");
        int maxRange = Integer.parseInt(scanner.nextLine());

        System.out.print("Araç değeri: ");
        float price = Float.parseFloat(scanner.nextLine());

        System.out.print("Saatlik Ücret: ");
        float hourlyPrice = Float.parseFloat(scanner.nextLine());

        System.out.print("Günlük Ücret: ");
        float dailyPrice = Float.parseFloat(scanner.nextLine());

        System.out.print("Hafatalık Ücret: ");
        float weeklyPrice = Float.parseFloat(scanner.nextLine());

        System.out.print("Aylık Ücret: ");
        float monthlyPrice = Float.parseFloat(scanner.nextLine());

        System.out.println("1- Otomobil");
        System.out.println("2- Helikopter");
        System.out.println("3- Motosiklet");
        System.out.print("Seçiminiz: ");
        String choiceVehicleType = scanner.nextLine();
        VehicleType vehicleType = null;

        switch (choiceVehicleType){
            case "1":
                vehicleType = VehicleType.CAR;
                break;
            case "2":
                vehicleType = VehicleType.HELICOPTER;
                break;
            case "3":
                vehicleType = VehicleType.MOTORCYCLE;
                break;
            default:
                System.out.println(ErrorMessages.INVALID_INPUT);
                break;
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setCc(cc);
        vehicle.setMaxRange(maxRange);
        vehicle.setPrice(price);
        vehicle.setHourlyPrice(hourlyPrice);
        vehicle.setDailyPrice(dailyPrice);
        vehicle.setWeeklyPrice(weeklyPrice);
        vehicle.setMonthlyPrice(monthlyPrice);
        vehicle.setVehicleType(vehicleType);

        VehicleDao vehicleDao = new VehicleDao();
        try {
            vehicleDao.create(vehicle);
            System.out.println("Araç kaydedildi!");
        } catch (SQLException e) {
            System.out.println(ErrorMessages.DONT_INSERT);
        }
    }
}
