package com.hmlab.ensp.config;

import com.hmlab.ensp.monitor.*;
import com.hmlab.ensp.terminal.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdapterConfiguration {
    @Bean @ConditionalOnMissingBean(TerminalConnector.class)
    TerminalConnector terminalConnector() { return new UnconfiguredTerminalConnector(); }
    @Bean @ConditionalOnMissingBean(PortStatusReader.class)
    PortStatusReader portStatusReader() { return new UnconfiguredPortStatusReader(); }
}
