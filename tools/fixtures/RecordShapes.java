package fixtures;

/*
 * Shapes the JADX record repair has to handle. verifyRecordRepair copies this
 * file, runs tools/jadx_repair.py on the copy and compiles the result, so a
 * regression in the transformer fails the build instead of silently producing
 * broken sources.
 */
public final class RecordShapes {
    /** Canonical constructor only: safe to turn into a real record. */
    public static final class Plain extends Record {
        private final int id;
        private final String name;

        public Plain(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int id() {
            return this.id;
        }

        public String name() {
            return this.name;
        }
    }

    /** Generic record with an interface, also convertible. */
    public static final class Generic<T extends Comparable<T>> extends Record implements Comparable<Generic<T>> {
        private final T value;
        private final long stamp;

        public Generic(final T value, final long stamp) {
            this.value = value;
            this.stamp = stamp;
        }

        public T value() {
            return this.value;
        }

        public long stamp() {
            return this.stamp;
        }

        public int compareTo(final Generic<T> other) {
            return this.value.compareTo(other.value);
        }
    }

    /** Constructor with validation: must stay a class, but needs value semantics. */
    public static final class Validated extends Record {
        private final float x;
        private final String label;

        public Validated(final float x, final String label) {
            this.x = x;
            this.label = label;
            if (x < 0.0f) {
                throw new IllegalArgumentException("x must be non-negative");
            }
        }

        public float x() {
            return this.x;
        }

        public String label() {
            return this.label;
        }
    }

    /** Field initialiser on one component: must stay a class. */
    public static final class Defaulted extends Record {
        private final String label = "unset";
        private final int id;

        public Defaulted(int id) {
            this.id = id;
        }

        public String label() {
            return this.label;
        }

        public int id() {
            return this.id;
        }
    }

    /** Already defines equals/hashCode/toString: the repair must not add duplicates. */
    public static final class Handwritten extends Record {
        private final int id;

        public Handwritten(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }

        public boolean equals(final Object o) {
            return o instanceof Handwritten && this.id == ((Handwritten) o).id;
        }

        public int hashCode() {
            return this.id;
        }

        public String toString() {
            return "<handwritten: " + this.id + ">";
        }
    }

    /** Record nested inside a record-producing class, exercises ordering. */
    public static final class Outer extends Record {
        private final Inner inner;
        private final String tag;

        public Outer(Inner inner, String tag) {
            this.inner = inner;
            this.tag = tag;
        }

        public Inner inner() {
            return this.inner;
        }

        public String tag() {
            return this.tag;
        }

        public static final class Inner extends Record {
            private final long pos;

            public Inner(long pos) {
                this.pos = pos;
            }

            public long pos() {
                return this.pos;
            }
        }
    }

    private RecordShapes() {
    }
}
