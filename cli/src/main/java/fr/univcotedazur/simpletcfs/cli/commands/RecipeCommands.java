package fr.univcotedazur.simpletcfs.cli.commands;

import fr.univcotedazur.simpletcfs.cli.model.CookieEnum;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Set;

@Component
public class RecipeCommands {

    private final RestClient restClient;

    public RecipeCommands(RestClient restClient) {
        this.restClient = restClient;
    }

    @Command(name = "recipes", description = "List all available recipes")
    public Set<CookieEnum> recipes() {
        return restClient.get()
                .uri("/recipes")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

}
