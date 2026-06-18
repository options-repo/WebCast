package com.example.webcast;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.mediarouter.app.MediaRouteButton;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.MediaLoadRequestData;
import com.google.android.gms.cast.framework.CastButtonFactory;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.cast.framework.SessionManagerListener;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Main Activity of the WebCast application.
 * Manages UI widgets, binds the Cast button to the MediaRouter framework,
 * and loads streaming URLs on the connected Chromecast receiver.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private EditText urlEditText;
    private Button sendToTvButton;
    private MediaRouteButton mediaRouteButton;

    private CastContext mCastContext;
    private SessionManager mSessionManager;
    private CastSession mCastSession;
    private SessionManagerListener<CastSession> mSessionManagerListener;

    private final Executor mExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind layout views
        urlEditText = findViewById(R.id.urlEditText);
        sendToTvButton = findViewById(R.id.castButton);
        mediaRouteButton = findViewById(R.id.mediaRouteButton);

        // Setup session listener to track Cast connection state changes
        setupSessionManagerListener();

        // Initialize CastContext asynchronously to avoid blocking the main UI thread during startup.
        CastContext.getSharedInstance(this, mExecutor)
                .addOnSuccessListener(castContext -> {
                    mCastContext = castContext;
                    mSessionManager = mCastContext.getSessionManager();
                    
                    // Bind the MediaRouteButton to the Google Cast framework.
                    // This handles device discovery and connection UI dialogs automatically.
                    CastButtonFactory.setUpMediaRouteButton(getApplicationContext(), mediaRouteButton);
                    
                    // Register the session manager listener
                    mSessionManager.addSessionManagerListener(mSessionManagerListener, CastSession.class);
                    
                    // Retrieve current cast session if already connected
                    mCastSession = mSessionManager.getCurrentCastSession();
                    Log.d(TAG, "CastContext initialized successfully.");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to initialize CastContext asynchronously: ", e);
                    Toast.makeText(this, "Cast SDK initialization failed. Cast features disabled.", Toast.LENGTH_LONG).show();
                });

        // Set up click listener for the "Send Video to TV" button
        sendToTvButton.setOnClickListener(v -> {
            String streamingUrl = urlEditText.getText().toString().trim();
            if (streamingUrl.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter a valid streaming URL", Toast.LENGTH_SHORT).show();
                return;
            }
            loadMediaOnChromecast(streamingUrl);
        });
    }

    /**
     * Instantiates the Cast Session Manager Listener to observe connection events.
     */
    private void setupSessionManagerListener() {
        mSessionManagerListener = new SessionManagerListener<CastSession>() {
            @Override
            public void onSessionStarting(@NonNull CastSession session) {
                Log.d(TAG, "Session starting...");
            }

            @Override
            public void onSessionStarted(@NonNull CastSession session, @NonNull String sessionId) {
                Log.d(TAG, "Session started. Connected to device: " + session.getCastDevice().getFriendlyName());
                mCastSession = session;
                Toast.makeText(MainActivity.this, "Connected to: " + session.getCastDevice().getFriendlyName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSessionStartFailed(@NonNull CastSession session, int error) {
                Log.e(TAG, "Session start failed with error code: " + error);
                mCastSession = null;
                Toast.makeText(MainActivity.this, "Connection failed. Error code: " + error, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onSessionEnding(@NonNull CastSession session) {
                Log.d(TAG, "Session ending...");
            }

            @Override
            public void onSessionEnded(@NonNull CastSession session, int error) {
                Log.d(TAG, "Session ended. Error code: " + error);
                mCastSession = null;
                Toast.makeText(MainActivity.this, "Disconnected from Chromecast.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSessionResuming(@NonNull CastSession session, @NonNull String sessionId) {
                Log.d(TAG, "Session resuming...");
            }

            @Override
            public void onSessionResumed(@NonNull CastSession session, boolean wasSuspended) {
                Log.d(TAG, "Session resumed!");
                mCastSession = session;
                Toast.makeText(MainActivity.this, "Connection resumed.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSessionResumeFailed(@NonNull CastSession session, int error) {
                Log.e(TAG, "Session resume failed with error: " + error);
                mCastSession = null;
            }

            @Override
            public void onSessionSuspended(@NonNull CastSession session, int reason) {
                Log.d(TAG, "Session suspended due to reason: " + reason);
            }
        };
    }

    /**
     * Loads the specified streaming video URL onto the connected Cast receiver.
     */
    private void loadMediaOnChromecast(String videoUrl) {
        // Fallback check: verify if a device is connected
        if (mCastSession == null || !mCastSession.isConnected()) {
            Toast.makeText(this, "Error: No Chromecast connected. Please select a device first using the Cast icon.", Toast.LENGTH_LONG).show();
            return;
        }

        RemoteMediaClient remoteMediaClient = mCastSession.getRemoteMediaClient();
        if (remoteMediaClient == null) {
            Toast.makeText(this, "Error: Remote media controls not available for this session.", Toast.LENGTH_LONG).show();
            return;
        }

        // Setup simple MediaMetadata
        MediaMetadata movieMetadata = new MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE);
        movieMetadata.putString(MediaMetadata.KEY_TITLE, "WebCast Video Stream");
        movieMetadata.putString(MediaMetadata.KEY_SUBTITLE, videoUrl);

        // Detect appropriate content type based on URL suffix or fallback to mp4
        String contentType = "video/mp4";
        if (videoUrl.contains(".m3u8")) {
            contentType = "application/x-mpegurl";
        } else if (videoUrl.contains(".mkv")) {
            contentType = "video/x-matroska";
        }

        // Build the MediaInfo object representing the stream payload
        MediaInfo mediaInfo = new MediaInfo.Builder(videoUrl)
                .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                .setContentType(contentType)
                .setMetadata(movieMetadata)
                .build();

        // Load the media into the remote client
        remoteMediaClient.load(new MediaLoadRequestData.Builder()
                .setMediaInfo(mediaInfo)
                .setAutoplay(true)
                .build())
                .setResultCallback(result -> {
                    if (result.getStatus().isSuccess()) {
                        Toast.makeText(MainActivity.this, "Casting video to TV successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Casting request failed: " + result.getStatus().getStatusMessage(), Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Media load request failed: " + result.getStatus().getStatusMessage());
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mSessionManager != null && mSessionManagerListener != null) {
            mCastSession = mSessionManager.getCurrentCastSession();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mSessionManager != null && mSessionManagerListener != null) {
            mSessionManager.removeSessionManagerListener(mSessionManagerListener, CastSession.class);
        }
    }
}
