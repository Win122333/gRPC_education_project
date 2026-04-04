package vk.chulkov;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;

@JsonFormat(shape = JsonFormat.Shape.ARRAY)
@JsonIgnoreProperties(ignoreUnknown = true) // for example bucket_id
@KeySpace("person")
public class Person {

    @Id
    @JsonProperty("id")
    public Integer id;

    @Field("is_married")
    @JsonProperty("isMarried")
    public Boolean isMarried;

    @JsonProperty("name")
    public String name;

    // constructors, getters, setters
}