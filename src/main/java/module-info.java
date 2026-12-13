module cl.nexotech {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.nexotech to javafx.fxml;
    opens cl.nexotech.controller to javafx.fxml;
    opens cl.nexotech.model to javafx.base;

    exports cl.nexotech;
    exports cl.nexotech.controller;
    exports cl.nexotech.model;
    exports cl.nexotech.dao;
    exports cl.nexotech.repository;
    exports cl.nexotech.exception;
    exports cl.nexotech.util;
}
