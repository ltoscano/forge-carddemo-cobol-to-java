package org.carddemo.batch.dataset;

import java.util.List;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.sharedcore.program.Dataset;

/**
 * A DD statement of a step once allocated: for each part, the dataset it was bound to (empty for in-stream data,
 * which has its cards instead).
 */
public record Allocation(Dd dd, List<Bound> parts) {

    public Allocation {
        parts = List.copyOf(parts);
    }

    /** One part: what the job wrote, and where it is now. */
    public record Bound(Dd.Part part, Dataset dataset) {

        public boolean inStream() {
            return part instanceof Dd.InStream;
        }

        public List<String> cards() {
            return part instanceof Dd.InStream s ? s.cards() : List.of();
        }

        /** The record format the job gives the dataset; empty if none. The internal reader takes fixed records. */
        public String recfm() {
            return switch (part) {
                case Dd.DataSet d -> d.recfm();
                case Dd.InternalReader r -> "F";
                default -> "";
            };
        }

        /** The record length the job gives the dataset; 0 if none. */
        public int lrecl() {
            return switch (part) {
                case Dd.DataSet d -> d.lrecl();
                case Dd.InternalReader r -> r.lrecl();
                default -> 0;
            };
        }
    }

    /** The only dataset of the DD; a concatenation or in-stream data is an error here. */
    public Dataset dataset() {
        if (parts.size() != 1 || parts.get(0).dataset() == null) {
            throw new IllegalStateException("DD " + dd.name() + " is not one dataset");
        }
        return parts.get(0).dataset();
    }

    /** The cards of in-stream data, in order, every part; empty if the DD has none. */
    public List<String> cards() {
        return parts.stream().flatMap(p -> p.cards().stream()).toList();
    }
}
