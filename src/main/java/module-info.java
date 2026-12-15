module cl.duoc.centrobotanicodalia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.centrobotanicodalia to javafx.fxml;
    opens cl.duoc.centrobotanicodalia.controller to javafx.fxml;
    opens cl.duoc.centrobotanicodalia.model to javafx.base;

    exports cl.duoc.centrobotanicodalia;
    exports cl.duoc.centrobotanicodalia.repository;
}