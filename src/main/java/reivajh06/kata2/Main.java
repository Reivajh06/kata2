package reivajh06.kata2;

import reivajh06.kata2.loaders.FileMobLoader;
import reivajh06.kata2.loaders.Loader;
import reivajh06.kata2.model.BehaviorType;
import reivajh06.kata2.model.Mob;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

public class Main {

	public static void main(String[] args) throws IOException {
		Loader loader = new FileMobLoader(new File("src/main/resources/minecraft_mobs.csv"));

		MobParser mobParser = new MobParser(",");

		ParseResult parseResult = mobParser.parseAllLines(loader.load());

		MobsAnalyzer analyzer = new MobsAnalyzer(parseResult.mobs());

		Map<BehaviorType, Integer> frequencies = new TreeMap<>(analyzer.groupFrequencies(analyzer.groupBy(Mob::behaviorType)));

		Path outputPath = Path.of("target", "mobs-summary.txt");
		Files.createDirectories(outputPath.getParent());

		try (MobWriter fileWriter = new MobWriter(new FileOutputStream(outputPath.toFile()))) {
			writeSummary(fileWriter, parseResult, frequencies);
		}

		MobWriter consoleWriter = new MobWriter(System.out);
		writeSummary(consoleWriter, parseResult, frequencies);
		consoleWriter.write("Summary also written to: %s%n".formatted(outputPath));
	}

	private static void writeSummary(MobWriter writer, ParseResult parseResult, Map<BehaviorType, Integer> frequencies) {
		writer.write("Mobs loaded: %d%n".formatted(parseResult.mobs().size()))
				.write("Mobs by behavior type: %s%n".formatted(frequencies));

		for(ParseError error : parseResult.parsingErrors()) {
			writer.write(error.errorMessage() + System.lineSeparator());
		}
	}
}