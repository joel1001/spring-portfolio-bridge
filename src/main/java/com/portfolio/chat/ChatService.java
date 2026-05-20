package com.portfolio.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.Locale;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

  private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

  private final ObjectMapper objectMapper;
  private final HttpClient httpClient =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

  @Value("${openai.api.key:}")
  private String apiKey;

  @Value("${openai.model:gpt-4o-mini}")
  private String model;

  private String brief = "";

  public ChatService(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @PostConstruct
  public void loadBrief() throws IOException {
    var resource = new ClassPathResource("portfolio-brief.md");
    if (!resource.exists()) {
      brief = "(No portfolio-brief.md on the classpath.)";
      return;
    }
    brief = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
  }

  public String answer(String message) {
    if (message == null || message.isBlank()) {
      return "Ask a question about the portfolio in the text box.";
    }
    if (apiKey == null || apiKey.isBlank()) {
      return noKeyFallback(message);
    }
    try {
      return callOpenAi(message);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return "The model call was interrupted.";
    } catch (Exception e) {
      return "Sorry, the model call failed: " + e.getMessage();
    }
  }

  /**
   * Without an API key we cannot call OpenAI; still reply in a conversational way so the UI feels
   * interactive and explains how to enable the real model.
   */
  private String noKeyFallback(String userMessage) {
    String normalized = userMessage.strip();
    boolean es = looksLikeSpanish(normalized);
    boolean greeting = isCasualGreeting(normalized);
    boolean aboutSite = mentionsPortfolioOrSite(normalized);

    String conversational =
        greeting
            ? (es ? greetingReplyEs() : greetingReplyEn())
            : aboutSite
                ? (es ? portfolioStubReplyEs() : portfolioStubReplyEn())
                : (es ? genericStubReplyEs(normalized) : genericStubReplyEn(normalized));

    String footer =
        es
            ? "\n\n---\n\n**Modo demo:** para respuestas generadas por IA según cada mensaje, exporta "
                + "`OPENAI_API_KEY` y reinicia el servicio en `backend/`.\n\n"
                + "**Extracto del brief del sitio** (contexto que usaría el modelo):\n\n"
            : "\n\n---\n\n**Demo mode:** for AI replies tailored to each message, export "
                + "`OPENAI_API_KEY` and restart the service in `backend/`.\n\n"
                + "**Site brief excerpt** (context the live model uses):\n\n";

    int cap = greeting ? Math.min(900, brief.length()) : Math.min(1600, brief.length());
    String excerpt = brief.substring(0, cap) + (brief.length() > cap ? "\n…" : "");

    return conversational + footer + excerpt;
  }

  private static boolean looksLikeSpanish(String m) {
    String lower = m.toLowerCase(Locale.ROOT);
    if (lower.chars().anyMatch(ch -> "áéíóúñ¿¡".indexOf(ch) >= 0)) {
      return true;
    }
    return containsAny(
        lower,
        " hola",
        "hola ",
        "buenos ",
        "buenas ",
        " cómo ",
        " como estas",
        "cómo estás",
        " que tal",
        "qué tal",
        " gracias",
        "pregunta",
        " sitio");
  }

  private static boolean containsAny(String haystack, String... needles) {
    for (String n : needles) {
      if (haystack.contains(n)) {
        return true;
      }
    }
    return false;
  }

  private static boolean isCasualGreeting(String m) {
    String lower = m.toLowerCase(Locale.ROOT).replace('?', ' ').trim();
    return containsAny(
            lower,
            "hola",
            "hello",
            "hey ",
            " hey",
            "hi there",
            "good morning",
            "good afternoon",
            "good evening",
            "how are you",
            "how's it going",
            "how is it going",
            "what's up",
            "buenos dias",
            "buenas tardes",
            "buenas noches",
            "que tal",
            "qué tal",
            "como estas",
            "cómo estás",
            "saludos",
            "good day")
        || lower.matches("^hi\\b.*")
        || lower.matches("^hey\\b.*");
  }

  private static boolean mentionsPortfolioOrSite(String m) {
    String lower = m.toLowerCase(Locale.ROOT);
    return containsAny(
        lower,
        "portfolio",
        "brief",
        "stack",
        "react",
        "typescript",
        "vite",
        "component",
        "joel",
        "leon",
        "león",
        "spring",
        "bridge",
        "8088",
        "firebase",
        "i18n",
        "jest");
  }

  private static String greetingReplyEs() {
    return "¡Hola! Estoy bien, gracias por preguntar — aquí estoy como asistente del portfolio de Joel.\n\n"
        + "Ahora mismo estás en **modo demo**: el servidor no tiene `OPENAI_API_KEY`, así que mi respuesta la "
        + "arma este servicio con reglas fijas (no es un modelo generando texto libre como ChatGPT). "
        + "Aun así quise saludarte y explicarte eso claramente.\n\n"
        + "Si configuras la clave y reinicias el bridge, podré mantener una conversación normal y anclada al "
        + "brief del sitio.";
  }

  private static String greetingReplyEn() {
    return "Hi — doing well, thanks for asking! I'm the portfolio assistant for Joel's site.\n\n"
        + "You're in **demo mode** right now: the server has no `OPENAI_API_KEY`, so this reply is built with "
        + "simple rules here (not a free-form model like ChatGPT). I still wanted to answer your greeting properly.\n\n"
        + "Set the key and restart the bridge for natural, brief-grounded conversation.";
  }

  private static String portfolioStubReplyEs() {
    return "Perfecto — suena a pregunta sobre el sitio o el stack.\n\n"
        + "Sin modelo en vivo solo puedo resumir con el texto fijo del **brief** que ves abajo; no adapto cada "
        + "respuesta como haría la IA con la clave activada. Más abajo va un extracto largo por si te sirve ya.";
  }

  private static String portfolioStubReplyEn() {
    return "Sounds like you're asking about the site or stack.\n\n"
        + "Without a live model I can only summarize from the static **brief** below—no deep interpretation per "
        + "message until you enable the API key. A longer excerpt follows.";
  }

  private static String genericStubReplyEs(String message) {
    return "Leí tu mensaje ("
        + safeOneLinePreview(message)
        + ").\n\n"
        + "En **modo demo** no hay modelo que adapte la respuesta a tu mensaje: te doy contexto del sitio con el brief embebido. "
        + "Para charla abierta con IA, añade `OPENAI_API_KEY` al bridge.";
  }

  private static String genericStubReplyEn(String message) {
    return "I've read your message ("
        + safeOneLinePreview(message)
        + ").\n\n"
        + "In **demo mode** there's no model rewriting it—I'm using the embedded brief for site context. "
        + "Add `OPENAI_API_KEY` to the bridge for open-ended AI chat.";
  }

  private static String safeOneLinePreview(String message) {
    String one = message.replace('\n', ' ').trim();
    if (one.length() > 120) {
      return one.substring(0, 117) + "…";
    }
    return one.isEmpty() ? "…" : one;
  }

  private String callOpenAi(String userMessage) throws Exception {
    String system = buildSystemPrompt();
    ObjectNode root = objectMapper.createObjectNode();
    root.put("model", model);
    root.put("temperature", 0.55);
    root.put("max_tokens", 900);
    ArrayNode messages = root.putArray("messages");
    ObjectNode sys = messages.addObject();
    sys.put("role", "system");
    sys.put("content", system);
    ObjectNode usr = messages.addObject();
    usr.put("role", "user");
    usr.put("content", userMessage);

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(OPENAI_URL))
            .timeout(Duration.ofSeconds(45))
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
            .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() < 200 || response.statusCode() >= 300) {
      JsonNode err = objectMapper.readTree(response.body());
      String msg = err.path("error").path("message").asText("HTTP " + response.statusCode());
      throw new IllegalStateException(msg);
    }

    JsonNode tree = objectMapper.readTree(response.body());
    return tree.path("choices").path(0).path("message").path("content").asText("").strip();
  }

  private String buildSystemPrompt() {
    return "You are the portfolio assistant for Joel León's developer portfolio site.\n"
        + "Be warm and conversational: respond naturally to greetings, small talk, and thanks—not only factual Q&A.\n"
        + "Still use the SITE BRIEF as the source of truth for anything about the site, stack, or sections.\n"
        + "If something is not in the brief, say you do not have that detail and suggest the on-page sections or contact.\n"
        + "Answer in the same language as the user's message when you can. Keep answers concise unless they ask for detail.\n\n"
        + "SITE BRIEF:\n"
        + brief;
  }
}
