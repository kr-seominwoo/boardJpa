package com.board.service.comment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.board.controller.comment.CommentForm;
import com.board.entity.Comment;
import com.board.entity.Member;
import com.board.entity.Post;

import com.board.repository.jpa.comment.CommentDTO;
import com.board.repository.jpa.comment.SliceResult;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import com.board.repository.CommentRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Transactional
    public CommentDTO createComment(Member member, CommentForm commentForm) {
        Long id = commentRepository.insertComment(member, commentForm);
        List<Long> parentIds = commentRepository.findAllParentIdsToRoot(id);
        commentRepository.incrementReplyCountAllParent(parentIds);

        Comment comment = commentRepository.findOne(id);
        return new CommentDTO(comment);
    }

    public List<CommentDTO> findComments(Long postId, int page) {
        return commentRepository.findComments(postId, page);
    }

    public SliceResult findReplyComments(Long postId, Long parentId, int page) {
        return commentRepository.findReplyCommentsAndHasNext(postId, parentId, page);
    }

    public Map<Long, Integer> findCommentCounts(List<Post> postList, String category) {
        if (postList.isEmpty()) {
            return new HashMap<>();
        }

        return commentRepository.findCounts(postList, category);
    }

    public Long findTotalCommentCount(Long postId) {
        return commentRepository.findTotalCommentCount(postId);
    }

    public Long findRootCommentCount(Long postId) {
        return commentRepository.findRootCommentCount(postId);
    }

    @Transactional
    public CommentDTO updateContent(Long commentId, String content) {
        Comment comment = commentRepository.findOne(commentId);
        comment.changeContent(content);
        return new CommentDTO(comment);
    }

    @Transactional
    public int like(Long commentId) {
        Comment comment = commentRepository.findOne(commentId);
        comment.incrementLikes();
        return comment.getLikes();
    }

    @Transactional
    public int dislike(Long commentId) {
        Comment comment = commentRepository.findOne(commentId);
        comment.incrementDisLike();
        return comment.getDislike();
    }

    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findOne(commentId);
        comment.blindComment();
        List<Long> allParentIdsToRoot = commentRepository.findAllParentIdsToRoot(commentId);
        commentRepository.decrementAllParentReplyCount(allParentIdsToRoot);
    }

    public boolean isMyComment(Member member, Long commentId) {
        Comment comment = commentRepository.findOne(commentId);
        return comment.getMemberId().equals(member.getId());
    }
}
