package fr.univcotedazur.simpletcfs.cli.commands;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Argument;
import org.springframework.stereotype.Component;

@Component
public class UtilCommands {

    @Command(name = "echo", description = "Write text on console (echo \"TEXT TO PRINT\")")
    public String echo(@Argument(index = 0) String text) {
        return text;
    }

}
