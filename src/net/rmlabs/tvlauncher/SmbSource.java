package net.rmlabs.tvlauncher;

import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.msfscc.FileAttributes;
import com.hierynomus.msfscc.fileinformation.FileIdBothDirectoryInformation;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.DiskShare;
import com.hierynomus.smbj.share.File;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * SMB2/3 image source backed by smbj. Each call opens its own connection,
 * does its work, and closes everything, so there are no connections left
 * dangling across the wallpaper controller's per-download lifecycle. Image
 * bytes are read fully into memory (wallpapers are small) and handed back as
 * a self-contained stream.
 */
public class SmbSource implements WpSource {
    private final String host, share, path, user, pass, domain;

    public SmbSource(String host, String share, String path,
                     String user, String pass, String domain) {
        this.host = host;
        this.share = share;
        this.path = normalize(path);
        this.user = user;
        this.pass = pass;
        this.domain = domain;
    }

    @Override
    public List<String> list() throws Exception {
        SMBClient client = new SMBClient();
        List<String> out = new ArrayList<String>();
        Connection conn = client.connect(host);
        try {
            Session session = conn.authenticate(auth());
            DiskShare disk = (DiskShare) session.connectShare(share);
            try {
                for (FileIdBothDirectoryInformation f : disk.list(path)) {
                    String name = f.getFileName();
                    if (".".equals(name) || "..".equals(name)) continue;
                    boolean dir = (f.getFileAttributes()
                            & FileAttributes.FILE_ATTRIBUTE_DIRECTORY.getValue()) != 0;
                    if (dir) continue;
                    if (!UrlSource.isImage(name)) continue;
                    out.add(path.isEmpty() ? name : path + "\\" + name);
                }
            } finally {
                disk.close();
            }
        } finally {
            conn.close();
            client.close();
        }
        return out;
    }

    @Override
    public InputStream open(String ref) throws Exception {
        SMBClient client = new SMBClient();
        Connection conn = client.connect(host);
        try {
            Session session = conn.authenticate(auth());
            DiskShare disk = (DiskShare) session.connectShare(share);
            try {
                File file = disk.openFile(ref,
                        EnumSet.of(AccessMask.GENERIC_READ), null,
                        SMB2ShareAccess.ALL, SMB2CreateDisposition.FILE_OPEN, null);
                try {
                    ByteArrayOutputStream buf = new ByteArrayOutputStream(1 << 20);
                    InputStream in = file.getInputStream();
                    byte[] chunk = new byte[65536];
                    int n;
                    while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
                    in.close();
                    return new ByteArrayInputStream(buf.toByteArray());
                } finally {
                    file.close();
                }
            } finally {
                disk.close();
            }
        } finally {
            conn.close();
            client.close();
        }
    }

    private AuthenticationContext auth() {
        if (user == null || user.isEmpty() || "guest".equalsIgnoreCase(user)) {
            return AuthenticationContext.guest();
        }
        return new AuthenticationContext(user,
                (pass == null ? "" : pass).toCharArray(),
                (domain == null ? "" : domain));
    }

    /** smbj uses backslash-separated paths relative to the share root. */
    private static String normalize(String p) {
        if (p == null) return "";
        p = p.trim().replace('/', '\\');
        while (p.startsWith("\\")) p = p.substring(1);
        while (p.endsWith("\\")) p = p.substring(0, p.length() - 1);
        return p;
    }
}
