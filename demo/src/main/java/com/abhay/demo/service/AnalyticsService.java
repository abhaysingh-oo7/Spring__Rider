package com.abhay.demo.service;

import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Service
public class AnalyticsService {

    private final MongoTemplate mongoTemplate;

    public AnalyticsService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // Calculate total earnings of a driver
    public Double getTotalEarnings(String driverUsername) {

        MatchOperation matchStage = match(
                where("driverUsername").is(driverUsername)
                        .and("status").is("COMPLETED")
        );

        GroupOperation groupStage = group().sum("fare").as("totalEarnings");

        Aggregation aggregation = newAggregation(matchStage, groupStage);

        Document result = mongoTemplate
                .aggregate(aggregation, "rides", Document.class)
                .getUniqueMappedResult();

        return result != null ? result.getDouble("totalEarnings") : 0.0;
    }
    public List<Document> ridesPerDay() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.project()
                        .andExpression("dateToString('%Y-%m-%d', $createdAt)")
                        .as("day"),
                Aggregation.group("day").count().as("count"),
                Aggregation.sort(Sort.Direction.ASC, "_id")
        );

        return mongoTemplate.aggregate(agg, "rides", Document.class)
                .getMappedResults();
    }

    public Document driverSummary(String driverUsername) {

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("driverUsername").is(driverUsername)),

                Aggregation.group("driverUsername")
                        .count().as("totalRides")
                        .sum(
                                ConditionalOperators.when(
                                        Criteria.where("status").is("COMPLETED")
                                ).then(1).otherwise(0)
                        ).as("completedRides")
                        .sum("fare").as("totalFare")
                        .avg("distanceKm").as("avgDistance")
        );

        return mongoTemplate.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();
    }

    public Document userSpending(String username) {

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(
                        Criteria.where("passengerUsername").is(username)
                                .and("status").is("COMPLETED")
                ),
                Aggregation.group("passengerUsername")
                        .count().as("completedRides")
                        .sum("fare").as("totalSpent")
        );

        return mongoTemplate.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();
    }




    public List<Document> statusSummary() {

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.group("status").count().as("count"),
                Aggregation.sort(Sort.Direction.ASC, "_id")
        );

        return mongoTemplate.aggregate(agg, "rides", Document.class)
                .getMappedResults();
    }



}
