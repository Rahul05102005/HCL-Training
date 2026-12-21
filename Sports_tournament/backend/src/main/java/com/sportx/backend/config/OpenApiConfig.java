package com.sportx.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.headers.Header;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.http.ProblemDetail;
import org.springframework.web.method.HandlerMethod;

import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SportX – Smart Sports Tournament Management Platform API")
                        .description("Production-grade RESTful APIs for tournament creation, smart scheduling, squad validation, live scoring, and leaderboard tracking.")
                        .version("1.0.0")
                        .contact(new Contact().name("SportX Engineering Team").email("support@sportx.dev"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT"))
                        .addSchemas("ProblemDetail", problemDetailSchema()));
    }

    @Bean
    public OperationCustomizer documentApiOperations() {
        return (operation, handlerMethod) -> {
            String methodName = handlerMethod.getMethod().getName();
            boolean authController = handlerMethod.getBeanType().getSimpleName().equals("AuthController");
            boolean publicAuthentication = authController && Set.of("login", "register", "googleLogin", "logout", "refresh").contains(methodName);
            boolean publicRead = methodName.startsWith("get") && !methodName.equals("getCurrentUser");
            boolean protectedOperation = !publicAuthentication && !publicRead;

            addErrorResponse(operation.getResponses(), "400", "Invalid request or validation failure");
            addErrorResponse(operation.getResponses(), "406", "The requested response format is not supported");
            addErrorResponse(operation.getResponses(), "500", "Unexpected server error");

            if (Set.of("createTournament", "createTeam", "addPlayer", "createFixture", "addScoreEvent", "register")
                    .contains(methodName)) {
                var created = operation.getResponses().remove("200");
                if (created != null) operation.getResponses().put("201", created.description("Resource created"));
            }
            if (methodName.equals("deleteTournament")) {
                operation.getResponses().remove("200");
                operation.getResponses().addApiResponse("204",
                        new io.swagger.v3.oas.models.responses.ApiResponse().description("Tournament deleted"));
            }

            if (protectedOperation) {
                if (operation.getSecurity() == null) {
                    operation.addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
                }
                addErrorResponse(operation.getResponses(), "401", "Authentication is required or credentials are invalid");
                addErrorResponse(operation.getResponses(), "403", "The caller does not have the required role or ownership");
            }
            if (methodName.equals("login") || methodName.equals("googleLogin") || methodName.equals("logout") || methodName.equals("refresh")) {
                addErrorResponse(operation.getResponses(), "401", "Credentials or token are invalid");
            }
            if (!Set.of("login", "googleLogin", "logout", "refresh", "getAllSports", "getAllVenues").contains(methodName)) {
                addErrorResponse(operation.getResponses(), "404", "A referenced resource does not exist");
            }
            if (methodName.equals("register") || Set.of("createTournament", "replaceTournament", "updateTournament",
                    "deleteTournament", "createTeam", "addPlayer", "createFixture", "addScoreEvent", "finalizeMatch")
                    .contains(methodName)) {
                addErrorResponse(operation.getResponses(), "409", "The request conflicts with the current resource state");
            }
            operation.getResponses().forEach((code, response) -> {
                if (code.startsWith("2") && response.getContent() != null) {
                    response.getContent().remove("application/problem+json");
                }
            });
            SportXExamples.apply(operation, methodName);
            addPaginationHeaders(operation, handlerMethod);
            return operation;
        };
    }

    private void addErrorResponse(ApiResponses responses, String code, String description) {
        Content content = new Content().addMediaType("application/problem+json",
                new io.swagger.v3.oas.models.media.MediaType().example(java.util.Map.of("status", Integer.parseInt(code), "detail", description)).schema(
                        new io.swagger.v3.oas.models.media.Schema<ProblemDetail>().$ref("#/components/schemas/ProblemDetail")));
        responses.addApiResponse(code, new io.swagger.v3.oas.models.responses.ApiResponse()
                .description(description)
                .content(content));
    }

    private void addPaginationHeaders(Operation operation, HandlerMethod handlerMethod) {
        String methodName = handlerMethod.getMethod().getName();
        if (!Set.of("getAllTournaments", "getTeamsByTournament", "getPlayersByTeam",
                "getMatchesByTournament", "getLiveMatches", "getScoreEvents").contains(methodName)
                || operation.getResponses().get("200") == null) {
            return;
        }
        io.swagger.v3.oas.models.responses.ApiResponse success = operation.getResponses().get("200");
        success.addHeaderObject("X-Total-Elements", new Header().description("Number of rows matching the query")
                .schema(new IntegerSchema().format("int64")));
        success.addHeaderObject("X-Page", new Header().description("Zero-based page returned")
                .schema(new IntegerSchema().format("int32")));
        success.addHeaderObject("X-Page-Size", new Header().description("Requested page size")
                .schema(new IntegerSchema().format("int32")));
        success.addHeaderObject("X-Total-Pages", new Header().description("Number of pages matching the query")
                .schema(new IntegerSchema().format("int32")));
        success.addHeaderObject("X-Has-Next", new Header().description("Whether another page exists")
                .schema(new io.swagger.v3.oas.models.media.BooleanSchema()));
        success.addHeaderObject("X-Has-Previous", new Header().description("Whether a previous page exists")
                .schema(new io.swagger.v3.oas.models.media.BooleanSchema()));
    }

    private io.swagger.v3.oas.models.media.Schema<?> problemDetailSchema() {
        return new ObjectSchema()
                .description("RFC 9457 problem response with a message extension retained for SportX clients")
                .addProperty("type", new StringSchema().format("uri"))
                .addProperty("title", new StringSchema())
                .addProperty("status", new IntegerSchema())
                .addProperty("detail", new StringSchema())
                .addProperty("instance", new StringSchema().format("uri"))
                .addProperty("message", new StringSchema())
                .addProperty("timestamp", new StringSchema().format("date-time"))
                .addProperty("details", new ArraySchema().items(new StringSchema()));
    }
}
