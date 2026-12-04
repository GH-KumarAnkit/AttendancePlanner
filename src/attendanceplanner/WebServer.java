package attendanceplanner;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import attendanceplanner.logic.AttendanceTracker;
import attendanceplanner.model.Prediction;
import attendanceplanner.model.Subject;
import attendanceplanner.schedule.ClassSchedule;
import attendanceplanner.utility.PrintPrediction;

/**
 * Small web server that connects the web page (web/index.html) to the existing
 * AttendancePlanner classes. Run this class instead of Main and open
 * http://localhost:8080 in a browser.
 */
public class WebServer {

	public static void main(String[] args) throws IOException {
		HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
		server.createContext("/", WebServer::servePage);
		server.createContext("/api/subjects", WebServer::serveSubjects);
		server.createContext("/api/predict", WebServer::servePrediction);
        server.createContext("/images/", WebServer::serveImage);
		server.start();
		System.out.println("Server running. Open http://localhost:8080 in your browser.");
	}

	/** Sends the HTML page. */
	private static void servePage(HttpExchange exchange) throws IOException {
		String html = Files.readString(Path.of("Web", "index.html"), StandardCharsets.UTF_8);
		send(exchange, 200, "text/html; charset=UTF-8", html);
	}

    /** Sends an image file from the Web/images folder. */
    private static void serveImage(HttpExchange exchange) throws IOException {
        try {
            String name = exchange.getRequestURI().getPath().substring("/images/".length());
            Path base = Path.of("Web", "images").toAbsolutePath().normalize();
            Path file = base.resolve(name).normalize();

            // Safety: only serve files that really are inside Web/images
            if (!file.startsWith(base) || !Files.isRegularFile(file)) {
                send(exchange, 404, "text/plain; charset=UTF-8", "Not found");
                return;
            }

            String lower = name.toLowerCase();
            String type = lower.endsWith(".png") ? "image/png"
                        : lower.endsWith(".webp") ? "image/webp"
                        : "image/jpeg";

            byte[] bytes = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        } catch (Exception e) {
            send(exchange, 404, "text/plain; charset=UTF-8", "Not found");
        }
    }
	
	/** Sends the subject names as a JSON array, e.g. ["DDCO","OS"]. */
	private static void serveSubjects(HttpExchange exchange) throws IOException {
		StringBuilder json = new StringBuilder("[");
		boolean first = true;
		for (String name : ClassSchedule.getSubjectNames()) {
			if (!first) {
				json.append(",");
			}
			json.append("\"").append(name.replace("\"", "\\\"")).append("\"");
			first = false;
		}
		json.append("]");
		send(exchange, 200, "application/json; charset=UTF-8", json.toString());
	}

	/**
	 * Reads the form values, runs the prediction, and sends back the result text.
	 */
	private static void servePrediction(HttpExchange exchange) throws IOException {
		PrintStream originalOut = System.out;
		ByteArrayOutputStream captured = new ByteArrayOutputStream();
		try {
			Map<String, String> p = parseQuery(exchange.getRequestURI().getRawQuery());

			String subjectName = p.get("subject");
			LocalDate asOfDate = LocalDate.parse(p.get("asOf"));
			LocalDate eventDate = LocalDate.parse(p.get("event"));
			int held = Integer.parseInt(p.get("held"));
			int attended = Integer.parseInt(p.get("attended"));
			String goalText = p.getOrDefault("goal", "").trim();

			// Capture whatever PrintPrediction prints, so the page shows the same text
			System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));

			Subject subject = new Subject(subjectName, attended, held, asOfDate);
			AttendanceTracker tracker = new AttendanceTracker(eventDate);
			Prediction prediction;
			if (goalText.isEmpty()) {
				prediction = tracker.analyze(subject);
			} else {
				prediction = tracker.analyze(subject, Double.parseDouble(goalText));
			}
			PrintPrediction.print(subject, prediction, eventDate);

			System.setOut(originalOut);
			String output = captured.toString(StandardCharsets.UTF_8).replaceAll("-{10,}", "").strip();
			send(exchange, 200, "text/plain; charset=UTF-8", output);
		} catch (Exception e) {
			System.setOut(originalOut);
			String message = (e.getMessage() == null) ? "Please check your input." : e.getMessage();
			send(exchange, 400, "text/plain; charset=UTF-8", "Error: " + message);
		}
	}

	/** Turns "a=1&b=2" into a Map, decoding special characters. */
	private static Map<String, String> parseQuery(String query) {
		Map<String, String> map = new HashMap<>();
		if (query == null) {
			return map;
		}
		for (String pair : query.split("&")) {
			String[] parts = pair.split("=", 2);
			String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
			String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
			map.put(key, value);
		}
		return map;
	}

	/** Writes a response back to the browser. */
	private static void send(HttpExchange exchange, int status, String type, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", type);
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(bytes);
		}
	}
}