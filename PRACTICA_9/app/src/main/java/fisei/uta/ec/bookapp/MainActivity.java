package fisei.uta.ec.bookapp;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.snackbar.Snackbar;

import fisei.uta.ec.bookapp.data.DatabaseDescription;

public class MainActivity extends AppCompatActivity
    implements ContactsFragment.ContactsFragmentListener,
    DetailFragment.DetailFragmentListener,
AddEditFragment.AddEditFragmentListener{

    public static final String CONTACT_URI = "contact_uri";
    private ContactsFragment contactsFragment;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (savedInstanceState == null && findViewById(R.id.fragmentContainer) != null) {
            contactsFragment = new ContactsFragment();
            FragmentTransaction transaction =
                    getSupportFragmentManager().beginTransaction();
            // Usamos un TAG para poder encontrar el fragmento más tarde
            transaction.add(R.id.fragmentContainer, contactsFragment, "contacts_fragment");
            transaction.commit();
        } else {
            // Recuperamos el fragmento usando el TAG
            contactsFragment = (ContactsFragment) getSupportFragmentManager().findFragmentByTag("contacts_fragment");
        }

    }
    @Override
    public void onContactSelected(Uri contactUri){
        if (findViewById(R.id.fragmentContainer) != null)
            displayContact(contactUri, R.id.fragmentContainer);
        else{
            getSupportFragmentManager().popBackStack();
            displayContact(contactUri, R.id.rightPaneContainer);
        }
    }

    @Override
    public void onAddContact(){
        if(findViewById(R.id.fragmentContainer) != null)
            displayAddEditFragment(R.id.fragmentContainer, null);
        else
            displayAddEditFragment(R.id.rightPaneContainer, null);
    }

    private void displayContact(Uri contactUri, int viewID){
        DetailFragment detailFragment = new DetailFragment();

        Bundle arguments = new Bundle();
        arguments.putParcelable(CONTACT_URI, contactUri);
        detailFragment.setArguments(arguments);

        FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();
        transaction.replace(viewID, detailFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void displayAddEditFragment(int viewID, Uri contactUri) {

        AddEditFragment addEditFragment = new AddEditFragment();

        if (contactUri != null) {
            Bundle arguments = new Bundle();
            arguments.putParcelable(CONTACT_URI, contactUri);
            addEditFragment.setArguments(arguments);
        }
        FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();
        transaction.replace(viewID, addEditFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    public void onContactDeleted(ContentValues deletedContact){
        getSupportFragmentManager().popBackStack();
        if (contactsFragment != null) {
            contactsFragment.updateContractList();
        }

        View view = findViewById(R.id.fragmentContainer);
        if (view == null) {
            view = findViewById(R.id.main_coordinator_layout); // Si existe un CoordinatorLayout en activity_main
        }
        if (view == null) {
            view = findViewById(android.R.id.content);
        }

        Snackbar.make(view, R.string.contact_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.undo, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        getContentResolver().insert(DatabaseDescription.Contact.CONTENT_URI, deletedContact);
                        if (contactsFragment != null) {
                            contactsFragment.updateContractList();
                        }
                    }
                }).show();
    }

    @Override
    public void onEditContact(Uri contactUri){
        if(findViewById(R.id.fragmentContainer) != null)
            displayAddEditFragment(R.id.fragmentContainer,contactUri);
        else
            displayAddEditFragment(R.id.rightPaneContainer, contactUri);
    }

    @Override
    public void onAddEditComplete(Uri contactUri){
        getSupportFragmentManager().popBackStack();
        
        if (contactsFragment != null) {
            contactsFragment.updateContractList();
        }

        if(findViewById(R.id.fragmentContainer) == null){
            getSupportFragmentManager().popBackStack();

            displayContact(contactUri, R.id.rightPaneContainer);
        }
    }

}
