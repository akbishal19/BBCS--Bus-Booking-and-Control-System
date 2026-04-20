package bus.reservation;

import javafx.beans.property.SimpleStringProperty;

public class PersonalInfoItem {
    private final SimpleStringProperty field;
    private final SimpleStringProperty value;

    public PersonalInfoItem(String field, String value) {
        this.field = new SimpleStringProperty(field);
        this.value = new SimpleStringProperty(value != null ? value : "");
    }

    public String getField() { return field.get(); }
    public String getValue() { return value.get(); }
    
    public SimpleStringProperty fieldProperty() { return field; }
    public SimpleStringProperty valueProperty() { return value; }
    
    public void setField(String field) { this.field.set(field); }
    public void setValue(String value) { this.value.set(value); }
}