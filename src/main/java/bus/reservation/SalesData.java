package bus.reservation;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class SalesData {
    private final SimpleStringProperty route;
    private final SimpleIntegerProperty bookings;
    private final SimpleIntegerProperty revenue;
    private final SimpleIntegerProperty seatsSold;
    private final SimpleDoubleProperty occupancyRate;

    public SalesData(String route, int bookings, int revenue, int seatsSold, double occupancyRate) {
        this.route = new SimpleStringProperty(route);
        this.bookings = new SimpleIntegerProperty(bookings);
        this.revenue = new SimpleIntegerProperty(revenue);
        this.seatsSold = new SimpleIntegerProperty(seatsSold);
        this.occupancyRate = new SimpleDoubleProperty(occupancyRate);
    }

    public String getRoute() { return route.get(); }
    public int getBookings() { return bookings.get(); }
    public int getRevenue() { return revenue.get(); }
    public int getSeatsSold() { return seatsSold.get(); }
    public double getOccupancyRate() { return occupancyRate.get(); }
    
    public SimpleStringProperty routeProperty() { return route; }
    public SimpleIntegerProperty bookingsProperty() { return bookings; }
    public SimpleIntegerProperty revenueProperty() { return revenue; }
    public SimpleIntegerProperty seatsSoldProperty() { return seatsSold; }
    public SimpleDoubleProperty occupancyRateProperty() { return occupancyRate; }
    
    public void setRoute(String route) { this.route.set(route); }
    public void setBookings(int bookings) { this.bookings.set(bookings); }
    public void setRevenue(int revenue) { this.revenue.set(revenue); }
    public void setSeatsSold(int seatsSold) { this.seatsSold.set(seatsSold); }
    public void setOccupancyRate(double occupancyRate) { this.occupancyRate.set(occupancyRate); }
}