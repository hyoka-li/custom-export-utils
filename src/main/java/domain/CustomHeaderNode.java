package domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CustomHeaderNode {
    String text;
    List<CustomHeaderNode> children = new ArrayList<>();
    int rowSpan;
    int colSpan;

    public CustomHeaderNode(String text) {
        this.text = text;
    }
}
