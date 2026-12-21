module br.com.programandofodacci.hazescontrapomberos {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.prefs;

    requires fr.brouillard.oss.cssfx;
    requires org.slf4j;
    requires org.fxmisc.undo;
    requires jamepad;
    requires okhttp3;
    requires com.google.gson;
    requires org.apache.logging.log4j;
    requires com.almasb.fxgl.all;
    requires com.gluonhq.attach.util;
    requires com.gluonhq.attach.audio;
    requires com.gluonhq.attach.storage;
    requires org.controlsfx.controls;
    requires com.fasterxml.jackson.core;
    requires atlantafx.base;
    requires org.bouncycastle.pkix;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.poi.ooxml.schemas;
    requires com.google.zxing;
    
    requires reactfx;

    opens br.com.programandofodacci.hazescontrapomberos to javafx.fxml;
    opens br.com.programandofodacci.hazescontrapomberos.models to br.com.programandofodacci.hazescontrapomberos, com.google.gson;
    opens br.com.programandofodacci.hazescontrapomberos.controllers
            to br.com.programandofodacci.hazescontrapomberos, com.google.gson;
    exports br.com.programandofodacci.hazescontrapomberos;
    exports br.com.programandofodacci.hazescontrapomberos.controllers;
    exports br.com.programandofodacci.hazescontrapomberos.models;
    exports br.com.programandofodacci.hazescontrapomberos.models.enums;
    exports br.com.programandofodacci.hazescontrapomberos.utils;
}
