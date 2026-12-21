package fr.univcotedazur.simpletcfs.cli;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.shell.core.command.Command;
import org.springframework.shell.core.command.CommandRegistry;

@Configuration(proxyBeanMethods = false)
public class CliShellConfiguration {

    @Bean
    Command scriptCommand(CommandRegistry commandRegistry) {
        return new ContinuingScriptCommand(commandRegistry);
    }
}
