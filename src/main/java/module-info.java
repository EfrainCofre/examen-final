module cl.duoc.limpioexpress {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.limpioexpress to javafx.fxml;
    opens cl.duoc.limpioexpress.controller to javafx.fxml;
    opens cl.duoc.limpioexpress.model to javafx.base;

    exports cl.duoc.limpioexpress;
}