package com.example.blazezero.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.blazezero.models.Node;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

public class LiveMapViewModel extends ViewModel {
    private final MutableLiveData<List<Node>> nodes = new MutableLiveData<>();

    public LiveData<List<Node>> getNodes() {
        return nodes;
    }

    public LiveMapViewModel() {
        fetchNodes();
    }

    private void fetchNodes() {
        FirebaseDatabase.getInstance().getReference("DeviceData").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Node> nodeList = new ArrayList<>();
                for (DataSnapshot nodeSnapshot : snapshot.getChildren()) {
                    Node node = nodeSnapshot.getValue(Node.class);
                    if (node != null) {
                        node.id = nodeSnapshot.getKey();
                        nodeList.add(node);
                    }
                }
                nodes.setValue(nodeList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }
}
