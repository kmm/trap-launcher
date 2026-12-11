package net.rmlabs.tvlauncher;

import java.io.InputStream;
import java.util.List;

/** A place images come from (web folder, SMB share, ...). */
public interface WpSource {
    /** List image references (absolute URLs, or "share/path" for SMB). */
    List<String> list() throws Exception;
    /** Open a stream for one reference from list(). Caller closes it. */
    InputStream open(String ref) throws Exception;
}
