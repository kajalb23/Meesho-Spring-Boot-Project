package consumers

import (
	"context"
	"encoding/json"
	"log"

	"sms-store/database"
	"sms-store/models"

	"github.com/IBM/sarama"
)

type smsConsumerHandler struct{}

func (h *smsConsumerHandler) Setup(sarama.ConsumerGroupSession) error   { return nil }
func (h *smsConsumerHandler) Cleanup(sarama.ConsumerGroupSession) error { return nil }

func (h *smsConsumerHandler) ConsumeClaim(
	sess sarama.ConsumerGroupSession,
	claim sarama.ConsumerGroupClaim,
) error {

	for msg := range claim.Messages() {

		var event models.SmsEvent

		if err := json.Unmarshal(msg.Value, &event); err != nil {
			log.Printf("Unmarshal error: %v", err)
			sess.MarkMessage(msg, "")
			continue
		}

		if err := database.StoreSmsEvent(event); err != nil {
			log.Printf("MongoDB insert error: %v", err)
		} else {
			log.Printf("Stored SMS for user %s", event.UserId)
		}

		sess.MarkMessage(msg, "")
	}

	return nil
}

func StartKafkaConsumer(brokers []string, topic string) {

	config := sarama.NewConfig()
	config.Consumer.Group.Rebalance.GroupStrategies =
		[]sarama.BalanceStrategy{sarama.NewBalanceStrategyRoundRobin()}

	config.Consumer.Offsets.Initial = sarama.OffsetOldest
	config.Consumer.Return.Errors = true

	consumerGroup, err := sarama.NewConsumerGroup(brokers, "sms-store-group", config)
	if err != nil {
		log.Fatalf("Failed to create consumer group: %v", err)
	}
	defer consumerGroup.Close()

	handler := &smsConsumerHandler{}

	for {
		// FIX: use context instead of nil
		if err := consumerGroup.Consume(
			context.Background(),
			[]string{topic},
			handler,
		); err != nil {
			log.Printf("Consumer error: %v", err)
		}
	}
}
