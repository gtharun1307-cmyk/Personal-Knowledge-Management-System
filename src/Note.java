/**
 * Note.java
 * Data model for one knowledge entry. Also knows how to convert itself
 * to / from one line of text (tab separated) for File I/O.
 */
public class Note {

    private final String id;
    private final String date;
    private final String category;
    private final String title;
    private final String tags;
    private final String content;

    public Note(String id, String date, String category,
                String title, String tags, String content) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.title = title;
        this.tags = tags;
        this.content = content;
    }

    // Getters (names are used by PropertyValueFactory in the TableView)
    public String getId()       { return id; }
    public String getDate()     { return date; }
    public String getCategory() { return category; }
    public String getTitle()    { return title; }
    public String getTags()     { return tags; }
    public String getContent()  { return content; }

    /** True if the search text appears in title, tags or content. */
    public boolean matches(String query) {
        if (query == null || query.isBlank()) return true;
        String q = query.toLowerCase();
        return title.toLowerCase().contains(q)
            || tags.toLowerCase().contains(q)
            || content.toLowerCase().contains(q);
    }

    /** Converts this note to one text line: id TAB date TAB category TAB title TAB tags TAB content */
    public String toLine() {
        return escape(id) + "\t" + escape(date) + "\t" + escape(category) + "\t"
             + escape(title) + "\t" + escape(tags) + "\t" + escape(content);
    }

    /** Parses one text line back into a Note. Throws IllegalArgumentException if malformed. */
    public static Note fromLine(String line) {
        String[] p = line.split("\t", -1);
        if (p.length < 6) {
            throw new IllegalArgumentException("Malformed record: " + line);
        }
        return new Note(unescape(p[0]), unescape(p[1]), unescape(p[2]),
                        unescape(p[3]), unescape(p[4]), unescape(p[5]));
    }

    // Keeps multi-line content on a single file line.
    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                if (next == 'n')       sb.append('\n');
                else if (next == 't')  sb.append('\t');
                else                   sb.append(next);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
