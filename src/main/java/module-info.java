module cl.duoc.centrobotanicodalia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.centrobotanicodalia to javafx.fxml;
    opens cl.duoc.centrobotanicodalia.controller to javafx.fxml;
    opens cl.duoc.centrobotanicodalia.model to javafx.base;

    exports cl.duoc.centrobotanicodalia;
}