package com.example.nammakelsa;

public class Booking {
    private String id;
    private String customerName;
    private String serviceType;
    private String price;
    private String status;
    private String address;
    private String time;
    private String date;

    public Booking(String id, String customerName, String serviceType, String price, String status, String address, String time, String date) {
        this.id = id;
        this.customerName = customerName;
        this.serviceType = serviceType;
        this.price = price;
        this.status = status;
        this.address = address;
        this.time = time;
        this.date = date;
    }

    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getServiceType() { return serviceType; }
    public String getPrice() { return price; }
    public String getStatus() { return status; }
    public String getAddress() { return address; }
    public String getTime() { return time; }
    public String getDate() { return date; }
}
