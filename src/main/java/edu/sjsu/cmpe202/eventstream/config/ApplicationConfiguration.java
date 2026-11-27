package edu.sjsu.cmpe202.eventstream.config;

import edu.sjsu.cmpe202.eventstream.classification.AccessRecordClassifier;
import edu.sjsu.cmpe202.eventstream.classification.ClassifierChain;
import edu.sjsu.cmpe202.eventstream.classification.DeviceEventClassifier;
import edu.sjsu.cmpe202.eventstream.classification.RecordClassifier;
import edu.sjsu.cmpe202.eventstream.classification.SensorReadingClassifier;
import edu.sjsu.cmpe202.eventstream.input.KeyValueLineParser;
import edu.sjsu.cmpe202.eventstream.output.JsonOutputWriter;
import edu.sjsu.cmpe202.eventstream.output.OutputWriter;
import edu.sjsu.cmpe202.eventstream.processing.AccessAggregator;
import edu.sjsu.cmpe202.eventstream.processing.Aggregator;
import edu.sjsu.cmpe202.eventstream.processing.AnalysisPipeline;
import edu.sjsu.cmpe202.eventstream.processing.DeviceAggregator;
import edu.sjsu.cmpe202.eventstream.processing.RecordHandlerRegistry;
import edu.sjsu.cmpe202.eventstream.processing.SensorAggregator;

import java.util.List;

public record ApplicationConfiguration(AnalysisPipeline pipeline,
                                       List<Aggregator<?>> aggregators,
                                       List<OutputWriter> writers) {
    public ApplicationConfiguration {
        aggregators = List.copyOf(aggregators);
        writers = List.copyOf(writers);
    }

    public static ApplicationConfiguration create() {
        SensorAggregator sensors = new SensorAggregator();
        DeviceAggregator devices = new DeviceAggregator();
        AccessAggregator access = new AccessAggregator();
        List<Aggregator<?>> aggregators = List.of(sensors, devices, access);

        List<RecordClassifier> classifiers = List.of(
                new SensorReadingClassifier(),
                new DeviceEventClassifier(),
                new AccessRecordClassifier()
        );

        AnalysisPipeline pipeline = new AnalysisPipeline(
                new KeyValueLineParser(),
                new ClassifierChain(classifiers),
                new RecordHandlerRegistry(aggregators)
        );
        return new ApplicationConfiguration(pipeline, aggregators, List.of(new JsonOutputWriter()));
    }
}
