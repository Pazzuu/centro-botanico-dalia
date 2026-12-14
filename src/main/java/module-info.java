module cl.duoc.centrobotanicodalia {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.centrobotanicodalia to javafx.fxml;
    exports cl.duoc.centrobotanicodalia;
}