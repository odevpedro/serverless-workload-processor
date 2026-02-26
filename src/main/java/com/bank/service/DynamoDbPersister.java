package com.bank.service;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.bank.domain.CreditDecision;
import java.util.UUID;

public class DynamoDbPersister {

    private final DynamoDB dynamoDB;

    public DynamoDbPersister() {
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.defaultClient();
        this.dynamoDB = new DynamoDB(client);
    }

    public void save(CreditDecision decision) {
        Table table = dynamoDB.getTable("credit-analysis");
        table.putItem(new Item()
            .withPrimaryKey("id", UUID.randomUUID().toString())
            .withString("customerId", decision.getCustomerId())
            .withBoolean("approved", decision.isApproved())
            .withDouble("approvedAmount", decision.getApprovedAmount())
            .withString("rejectionReason",
                decision.getRejectionReason() != null ? decision.getRejectionReason() : "")
        );
    }
}
