package attendanceplanner.io;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import attendanceplanner.exceptions.InvalidFileReaderException;

public class ScheduleAndDatesFileReader {

	public static Map<String, Map<DayOfWeek, Integer>> loadSchedule() throws IOException, InvalidFileReaderException {

		String filePath = "schedule.csv";

		Map<String, Map<DayOfWeek, Integer>> schedule = new HashMap<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

			String line;
			reader.readLine();

			while ((line = reader.readLine()) != null) {

				if (line.isBlank()) {
					continue;
				}

				String[] parts = line.split(",");

				if (parts.length != 3) {
					throw new InvalidFileReaderException("Expected 3 columns in schedule line: " + line);
				}

				String name = parts[0].trim().toUpperCase(Locale.ROOT);

				try {

					DayOfWeek day = DayOfWeek.valueOf(parts[1].trim().toUpperCase());
					int numberOfClasses = Integer.parseInt(parts[2].trim());

					schedule.computeIfAbsent(name, k -> new HashMap<>()).put(day, numberOfClasses);

				} catch (IllegalArgumentException e) {
					throw new InvalidFileReaderException("Bad day or number in schedule line: " + line);
				}

			}
		} catch (FileNotFoundException e) {
			throw new FileNotFoundException("The CSV file: schedule, not found: " + filePath);

		} catch (IOException e) {
			throw new IOException("Could not read " + filePath, e);
		}

		return schedule;
	}

	public static Set<LocalDate> loadNoClassDates() throws IOException, InvalidFileReaderException {

		String filePath = "no_class_dates.csv";

		Set<LocalDate> noClassDates = new HashSet<>();

		try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

			String line;
			br.readLine();

			while ((line = br.readLine()) != null) {

				if (line.isBlank()) {
					continue;
				}

				String[] parts = line.split(",");

				if (parts.length != 1) {
					throw new InvalidFileReaderException("Expected 1 column in the line: " + line);
				}

				try {
					LocalDate date = LocalDate.parse(parts[0].trim());
					noClassDates.add(date);
				} catch (DateTimeParseException e) {
					throw new InvalidFileReaderException("Bad date in no-class dates line: " + line);
				}

			}
		} catch (FileNotFoundException e) {
			throw new FileNotFoundException("File not found: " + filePath);
		} catch (IOException e) {
			throw new IOException("Could not read " + filePath, e);
		}

		return noClassDates;
	}
}
