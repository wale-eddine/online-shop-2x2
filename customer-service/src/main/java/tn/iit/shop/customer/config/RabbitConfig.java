package tn.iit.shop.customer.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
  public static final String EXCHANGE = "order.exchange";
  public static final String QUEUE = "order.created.queue";
  public static final String ROUTING_KEY = "order.created";

  @Bean
  public DirectExchange orderExchange() { return new DirectExchange(EXCHANGE); }

  @Bean
  public Queue orderCreatedQueue() { return new Queue(QUEUE, true); }

  @Bean
  public Binding orderCreatedBinding(Queue orderCreatedQueue, DirectExchange orderExchange) {
    return BindingBuilder.bind(orderCreatedQueue).to(orderExchange).with(ROUTING_KEY);
  }

  @Bean
  public MessageConverter jsonMessageConverter() { return new JacksonJsonMessageConverter(); }
}
