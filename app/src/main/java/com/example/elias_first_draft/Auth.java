package com.example.elias_first_draft;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class Auth {

    interface onAuthListener {
        void onAuthComplete(boolean success);
    }

    // this is a single instance for all Auth objects!!!!!
    private FirebaseAuth auth = FirebaseAuth.getInstance();

    public boolean hasUserAuthenticated() {

        return (auth.getCurrentUser()!=null);

    }

    public String getUID()
    {
        return auth.getCurrentUser().getUid();
    }
    // כדאי להוסיף לפונקציה הזו שתחזיר רק במידה ויש אותנטיקציה? לעשות שימוש בפונקציה אחת למעלה?

    // will not wait to finish auth
    // onComplete will be in a different place
    public void authenticateUser(String email, String password, String nickname, onAuthListener listener) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    auth = FirebaseAuth.getInstance();
                    // add the nickname
                    UserProfileChangeRequest profileChangeRequest = new UserProfileChangeRequest.Builder()
                            .setDisplayName(nickname)
                            .build();
                    getFBUser().updateProfile(profileChangeRequest).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (listener != null)
                                listener.onAuthComplete(task.isSuccessful());
                        }


                    });
                } else // we failed
                    if (listener != null)
                        listener.onAuthComplete(task.isSuccessful());
            }
        });
    }

    public String getUserName()
    {
        return getFBUser().getDisplayName();
    }

    public void signOut(){
        auth.signOut();
    }

    public FirebaseUser getFBUser() {
        return auth.getCurrentUser();
    }

}
