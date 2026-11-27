package edu.sjsu.cmpe202.eventstream.classification;

import edu.sjsu.cmpe202.eventstream.domain.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.domain.Severity;
import edu.sjsu.cmpe202.eventstream.input.ParsedFields;

import java.util.Optional;

public class DeviceEventClassifier implements RecordClassifier {
    @Override
    public Optional<DeviceEvent> classify(ParsedFields fields) {
        if (!fields.contains("severity") || !fields.contains("device")) {
            return Optional.empty();
        }
        String device = fields.get("device");
        if (device.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new DeviceEvent(device, Severity.valueOf(fields.get("severity"))));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}

