package bus.reservation;

import javafx.beans.property.SimpleStringProperty;

public class SeatInfo {
    private final SimpleStringProperty seat;
    private final SimpleStringProperty price;
    private final SimpleStringProperty status;
    private final SimpleStringProperty date;
    private final SimpleStringProperty time;

    public SeatInfo(String seat, String price, String status, String date, String time) {
        this.seat = new SimpleStringProperty(seat);
        this.price = new SimpleStringProperty(price);
        this.status = new SimpleStringProperty(status);
        this.date = new SimpleStringProperty(date);
        this.time = new SimpleStringProperty(time);
    }

    public String getSeat() { return seat.get(); }
    public String getPrice() { return price.get(); }
    public String getStatus() { return status.get(); }
    public String getDate() { return date.get(); }
    public String getTime() { return time.get(); }
    
    public SimpleStringProperty seatProperty() { return seat; }
    public SimpleStringProperty priceProperty() { return price; }
    public SimpleStringProperty statusProperty() { return status; }
    public SimpleStringProperty dateProperty() { return date; }
    public SimpleStringProperty timeProperty() { return time; }
    
    public void setSeat(String seat) { this.seat.set(seat); }
    public void setPrice(String price) { this.price.set(price); }
    public void setStatus(String status) { this.status.set(status); }
    public void setDate(String date) { this.date.set(date); }
    public void setTime(String time) { this.time.set(time); }
}