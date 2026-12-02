package model;

import java.io.IOException;
import java.time.LocalDate;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public class LocalDateAdapter extends TypeAdapter<LocalDate> {

    @Override
    public void write(JsonWriter out, LocalDate fecha) throws IOException {

        if (fecha == null) {
            out.nullValue();
        } else {
            out.value(fecha.toString());
        }
    }

    @Override
    public LocalDate read(JsonReader in) throws IOException {

        if (in.peek() == com.google.gson.stream.JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        return LocalDate.parse(in.nextString());
    }
}
