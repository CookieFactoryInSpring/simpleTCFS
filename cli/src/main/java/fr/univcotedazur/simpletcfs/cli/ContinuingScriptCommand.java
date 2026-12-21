package fr.univcotedazur.simpletcfs.cli;

import org.springframework.shell.core.FileInputProvider;
import org.springframework.shell.core.InputReader;
import org.springframework.shell.core.command.AbstractCommand;
import org.springframework.shell.core.command.CommandContext;
import org.springframework.shell.core.command.CommandExecutionException;
import org.springframework.shell.core.command.CommandExecutor;
import org.springframework.shell.core.command.CommandOption;
import org.springframework.shell.core.command.CommandParser;
import org.springframework.shell.core.command.CommandRegistry;
import org.springframework.shell.core.command.DefaultCommandParser;
import org.springframework.shell.core.command.ExitStatus;
import org.springframework.shell.core.command.ParsedInput;

import java.io.File;
import java.util.List;
import java.util.Objects;

/**
 * Replays a script, optionally reporting command failures instead of aborting it.
 *
 * <p>The bundled Spring Shell 4 script command stops at the first non-zero command
 * result. The teaching demo deliberately includes failing requests to demonstrate
 * backend error responses, so it opts into continuation.</p>
 */
public class ContinuingScriptCommand extends AbstractCommand {

    private final CommandParser commandParser;
    private final CommandExecutor commandExecutor;
    private final InputReader inputReader = new InputReader() {
    };

    public ContinuingScriptCommand(CommandRegistry commandRegistry) {
        super("script", "Execute commands from a script file", "Built-In Commands");
        this.commandParser = new DefaultCommandParser(commandRegistry);
        this.commandExecutor = new CommandExecutor(commandRegistry);
    }

    @Override
    public String getHelp() {
        return "script -f <file> [--continue-on-error true]\n\n"
                + "Execute commands from a script file. By default, stop after a command failure.";
    }

    @Override
    public List<CommandOption> getOptions() {
        return List.of(CommandOption.with()
                .type(String.class)
                .shortName('f')
                .longName("file")
                .required(true)
                .description("The absolute path to the script file to execute")
                .build(), CommandOption.with()
                .type(Boolean.class)
                .longName("continue-on-error")
                .required(false)
                .defaultValue("false")
                .description("Continue executing later lines after a command failure")
                .build());
    }

    @Override
    public ExitStatus doExecute(CommandContext commandContext) throws Exception {
        String scriptFile = commandContext.parsedInput().options().stream()
                .filter(option -> "file".equals(option.longName()) || option.shortName() == 'f')
                .map(CommandOption::value)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Script command expects option --file or -f with exactly one absolute file path."));
        boolean continueOnError = commandContext.parsedInput().options().stream()
                .filter(option -> "continue-on-error".equals(option.longName()))
                .map(CommandOption::value)
                .filter(Objects::nonNull)
                .map(Boolean::parseBoolean)
                .findFirst()
                .orElse(false);

        try (FileInputProvider inputProvider = new FileInputProvider(new File(scriptFile))) {
            String input;
            while ((input = inputProvider.readInput()) != null) {
                if (!input.isBlank()) {
                    executeCommand(commandContext, input, continueOnError);
                }
            }
        }
        return ExitStatus.OK;
    }

    private void executeCommand(CommandContext scriptContext, String input, boolean continueOnError) {
        try {
            ParsedInput parsedInput = commandParser.parse(input);
            CommandContext commandContext = new CommandContext(parsedInput, scriptContext.commandRegistry(),
                    scriptContext.outputWriter(), inputReader);
            ExitStatus exitStatus = commandExecutor.execute(commandContext);
            if (exitStatus.code() != ExitStatus.OK.code()) {
                if (continueOnError) {
                    println(exitStatus.description(), scriptContext);
                } else {
                    throw new CommandExecutionException(
                            "Unable to execute command " + parsedInput.commandName() + ": " + exitStatus.description(),
                            exitStatus.code());
                }
            }
        } catch (CommandExecutionException exception) {
            if (continueOnError) {
                println(rootCauseMessage(exception), scriptContext);
            } else {
                throw exception;
            }
        } catch (Exception exception) {
            if (continueOnError) {
                println(exception.getMessage(), scriptContext);
            } else {
                throw new CommandExecutionException("Unable to execute command from script", exception);
            }
        }
    }

    private String rootCauseMessage(Throwable exception) {
        Throwable rootCause = exception;
        while (rootCause.getCause() != null) {
            rootCause = rootCause.getCause();
        }
        return rootCause.getMessage();
    }
}
