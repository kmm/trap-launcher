package net.rmlabs.tvlauncher;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * SMB2/3 image source. Stub for now (Phase C); the smbj-backed implementation
 * lands in Phase D.
 */
public class SmbSource implements WpSource {
    private final String host, share, path, user, pass, domain;

    public SmbSource(String host, String share, String path,
                     String user, String pass, String domain) {
        this.host = host; this.share = share; this.path = path;
        this.user = user; this.pass = pass; this.domain = domain;
    }

    @Override
    public List<String> list() throws Exception {
        // Not wired up yet.
        return new ArrayList<String>();
    }

    @Override
    public InputStream open(String ref) throws Exception {
        throw new UnsupportedOperationException("SMB not implemented yet");
    }
}
