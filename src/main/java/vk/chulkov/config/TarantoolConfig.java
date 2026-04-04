package vk.chulkov.config;

import io.tarantool.client.TarantoolClient;
import io.tarantool.client.box.TarantoolBoxClient;
import io.tarantool.client.box.TarantoolBoxSpace;
import io.tarantool.client.crud.TarantoolCrudClient;
import io.tarantool.client.factory.TarantoolBoxClientBuilder;
import io.tarantool.client.factory.TarantoolFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TarantoolConfig {
    @Value("${tarantool.host:localhost}") String host;
    @Value("${tarantool.port:3301}") Integer port;
    @Value("${tarantool.user:app_user}") String user;
    @Value("${tarantool.password:pass}") String password;
    @Value("${tarantool.space:KV}") String space;

    @Bean
    public TarantoolBoxSpace getSpace(TarantoolBoxClient client) {
        return client.space(space);
    }
    @Bean
    public TarantoolBoxClient getClient() throws Exception {
        return TarantoolFactory.box()
                .withHost(host)
                .withPort(port)
                .withUser(user)
                .withPassword(password)
                .build();
    }
}
