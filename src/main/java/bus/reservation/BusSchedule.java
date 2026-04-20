package bus.reservation;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class BusSchedule {
    private final SimpleStringProperty busNo;
    private final SimpleStringProperty date;
    private final SimpleStringProperty time;
    private final SimpleStringProperty price;
    private final SimpleIntegerProperty seatsAvailable;

    public BusSchedule(String busNo, String date, String time, String price, int seatsAvailable) {
        this.busNo = new SimpleStringProperty(busNo);
        this.date = new SimpleStringProperty(date);
        this.time = new SimpleStringProperty(time);
        this.price = new SimpleStringProperty(price);
        this.seatsAvailable = new SimpleIntegerProperty(seatsAvailable);
    }

    public String getBusNo() { return busNo.get(); }
    public String getDate() { return date.get(); }
    public String getTime() { return time.get(); }
    public String getPrice() { return price.get(); }
    public int getSeatsAvailable() { return seatsAvailable.get(); }
    
    public SimpleStringProperty busNoProperty() { return busNo; }
    public SimpleStringProperty dateProperty() { return date; }
    public SimpleStringProperty timeProperty() { return time; }
    public SimpleStringProperty priceProperty() { return price; }
    public SimpleIntegerProperty seatsAvailableProperty() { return seatsAvailable; }
    
    public void setBusNo(String busNo) { this.busNo.set(busNo); }
    public void setDate(String date) { this.date.set(date); }
    public void setTime(String time) { this.time.set(time); }
    public void setPrice(String price) { this.price.set(price); }
    public void setSeatsAvailable(int seatsAvailable) { this.seatsAvailable.set(seatsAvailable); }
}