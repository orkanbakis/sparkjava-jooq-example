package org.orkanbakis.utility;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.time.LocalDate;

public class GsonUtility {

  public static Gson gson() {
    return new GsonBuilder().registerTypeAdapter(LocalDate.class,
            (JsonSerializer<LocalDate>) (src, _, _) -> new JsonPrimitive(src.toString()))
        .registerTypeAdapter(LocalDate.class,
            (JsonDeserializer<LocalDate>) (json, _, _) -> LocalDate.parse(json.getAsString())).create();
  }
}
