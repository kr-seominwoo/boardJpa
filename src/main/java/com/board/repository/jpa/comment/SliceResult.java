package com.board.repository.jpa.comment;

import java.util.List;

public record SliceResult(List<CommentDTO> list, boolean hasNext) {
}
