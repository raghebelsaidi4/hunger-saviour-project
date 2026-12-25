package com.hunger.saviour.portal.model;

import jakarta.persistence.Id;
import org.springframework.data.annotation.Document;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(indexName = "restaurants")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantDocument {

    @Id
    private String id;

    @Field(type = FieldType.Text)
    private String restaurantName;

    @Field(type = FieldType.Text)
    private String location;

    @Field(type = FieldType.Text)
    private String cuisineType;

    @Field(type = FieldType.Double)
    private Double rating;

    @Field(type = FieldType.Keyword)
    private String imageUrl;
}