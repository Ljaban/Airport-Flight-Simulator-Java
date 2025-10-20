package csv;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public interface CSV_Reader<T> {
	ArrayList<T> readAll() throws IOException;
}
