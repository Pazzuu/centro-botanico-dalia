module cl.duoc.centrobotanicodalia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.centrobotanicodalia to javafx.fxml;
    exports cl.duoc.centrobotanicodalia;
}