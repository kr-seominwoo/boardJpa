package com.board.controller.comment;

import java.io.IOException;
import java.util.List;

import com.board.repository.jpa.comment.CommentDTO;
import com.board.repository.jpa.comment.SliceResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.board.entity.Member;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.board.common.LoginCheck;
import com.board.service.comment.CommentService;

@Controller
@RequestMapping("/board/{category}/{postId}/comment/")
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@ResponseBody
	@PostMapping("/create")
	public ModelAndView createComment(@PathVariable String category, @PathVariable Long postId, Long parentId, String content, ModelAndView mv, HttpServletRequest request, HttpServletResponse response) throws IOException {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			mv.addObject("message", CommentErrorMessage.LOGIN_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.UNAUTHORIZED);
			return mv;
		}

		CommentForm commentForm = new CommentForm(postId, parentId, category, content);
		CommentDTO dto = commentService.createComment(member, commentForm);
		mv.addObject("member", member);
		mv.addObject("comment", dto);
		mv.setViewName("comment");
		return mv;
	}

	/*
		댓글과 대댓글 추가를 나눈 버전
		필요없어질 경우 삭제할 예정

	@PostMapping("/create")
	public ModelAndView createComment(@PathVariable String category, @PathVariable Long postId, String content, ModelAndView mv, HttpServletRequest request, HttpServletResponse response) throws IOException {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			mv.addObject("message", CommentErrorMessage.LOGIN_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.UNAUTHORIZED);
			return mv;
		}

		CommentForm commentForm = new CommentForm(postId, 0L, category, content);
		Comment comment = commentService.createComment(member, commentForm);
		if (comment == null) {
			mv.addObject("message", CommentErrorMessage.SERVER_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
		} else {
			mv.addObject("member", member);
			mv.setViewName("redirect:/board/" + category + "/" + postId + "/comment/list?page=" + 1);
		}

		return mv;
	}

	@PostMapping("/reply/{parentId}")
	public ModelAndView createReplyComment(@PathVariable String category, @PathVariable Long postId,
			@PathVariable Long parentId, String content, HttpServletRequest request, HttpServletResponse response,
			ModelAndView mv) throws IOException {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			mv.addObject("message", CommentErrorMessage.LOGIN_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.UNAUTHORIZED);
			return mv;
		}

		CommentForm commentForm = new CommentForm(postId, parentId, category, content);
		Comment comment = commentService.createComment(member, commentForm);
		if (comment == null) {
			mv.addObject("message", CommentErrorMessage.SERVER_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
		} else {
			mv.addObject("member", member);
			mv.setViewName("replyComment");
			CommentDTO commentDTO = new CommentDTO(comment, 0);
			mv.addObject("comment", commentDTO);
		}

		return mv;
	}

	 */

	@GetMapping("/list")
	public String list(@PathVariable String category, @PathVariable Long postId, int page, Model model,
			HttpServletRequest request) {
		Member member = LoginCheck.getMemberFromSession(request);
        model.addAttribute("member", member);

		List<CommentDTO> list = commentService.findComments(postId, page);

		final long rootCommentCount = commentService.findRootCommentCount(postId);
		final int lastPage = (int) (rootCommentCount % CommentConst.COUNT_PER_PAGE == 0 ? rootCommentCount / CommentConst.COUNT_PER_PAGE
				: rootCommentCount / CommentConst.COUNT_PER_PAGE + 1);
		final int startPage = ((int) Math.ceil((double) page / CommentConst.PAGER) - 1) * CommentConst.PAGER + 1;
		final int endPage = Math.min(lastPage, startPage + 4);

		final long totalCommentCount = commentService.findTotalCommentCount(postId);
		model.addAttribute("totalCommentCount", totalCommentCount);
		model.addAttribute("commentList", list);
		model.addAttribute("page", page);
		model.addAttribute("category", category);
		model.addAttribute("postId", postId);
		model.addAttribute("startPage", startPage);
		model.addAttribute("endPage", endPage);
		model.addAttribute("lastPage", lastPage);
		return "commentList";
	}

//	@GetMapping("/reply/{commentId}")
//	public String reply(@PathVariable String category, @PathVariable Long postId, @PathVariable long commentId,
//			Model model, HttpServletRequest request) {
//		Member member = LoginCheck.getMemberFromSession(request);
//		model.addAttribute("member", member);
//
//		List<CommentDTO> list = commentService.findReplyComments(postId, commentId);
//		model.addAttribute("list", list);
//		return "replyCommentList";
//	}

	@GetMapping("/reply/{commentId}")
	public String reply(@PathVariable String category, @PathVariable Long postId, @PathVariable Long commentId, int page,
						Model model, HttpServletRequest request) {
		Member member = LoginCheck.getMemberFromSession(request);
		model.addAttribute("member", member);

		SliceResult sliceResult = commentService.findReplyComments(postId, commentId, page);
		if (sliceResult.hasNext()) {
			model.addAttribute("nextPage", page + 1);
		}
		model.addAttribute("list", sliceResult.list());
		model.addAttribute("hasNext", sliceResult.hasNext());
		model.addAttribute("category", category);
		model.addAttribute("postId", postId);
		model.addAttribute("commentId", commentId);
		return "replyCommentList";
	}

	@ResponseBody
	@GetMapping("/total")
	public Long commentTotal(@PathVariable Long postId) {
		return commentService.findTotalCommentCount(postId);
	}

	@PostMapping("/likes")
	public ModelAndView likes(Long commentId, ModelAndView mv, HttpServletRequest request, HttpServletResponse response) {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			mv.addObject("message", CommentErrorMessage.LOGIN_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.UNAUTHORIZED);
		} else {
			int currentLike = commentService.like(commentId);
			mv.addObject(currentLike);
		}

		return mv;
	}

	@PostMapping("/dislike")
	public ModelAndView dislike(Long commentId, ModelAndView mv, HttpServletRequest request, HttpServletResponse response) {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			mv.addObject("message", CommentErrorMessage.LOGIN_ERROR);
			mv.setViewName("error");
			mv.setStatus(HttpStatus.UNAUTHORIZED);
		} else {
			int currentLike = commentService.dislike(commentId);
			mv.addObject(currentLike);
		}

		return mv;
	}

	@PostMapping("/update/{commentId}")
	public ModelAndView update(@PathVariable String category, @PathVariable Long commentId, String content, ModelAndView mv,
			HttpServletRequest request, HttpServletResponse response) throws IOException {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			mv.setStatus(HttpStatus.UNAUTHORIZED);
			mv.addObject("message", CommentErrorMessage.LOGIN_ERROR);
			mv.setViewName("error");
			return mv;
		}

		if (!commentService.isMyComment(member, commentId)) {
			mv.setStatus(HttpStatus.UNAUTHORIZED);
			mv.addObject("message", CommentErrorMessage.MY_COMMENT_ERROR);
			mv.setViewName("error");
			return mv;
		}

		CommentDTO comment = commentService.updateContent(member, category, commentId, content);
		if (comment == null) {
			mv.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
			mv.addObject("message", CommentErrorMessage.SERVER_ERROR);
			mv.setViewName("error");
			return mv;
		}

		mv.addObject("comment", comment);
		mv.addObject("member", member);
		mv.setViewName("comment");
		return mv;
	}

	@PostMapping("/delete/{commentId}")
	public ResponseEntity<String> delete(@PathVariable String category, @PathVariable Long commentId, Model model,
			HttpServletRequest request, HttpServletResponse response) throws IOException {
		Member member = LoginCheck.getMemberFromSession(request);
		if (!LoginCheck.isLoggedIn(member)) {
			return new ResponseEntity<String>(CommentErrorMessage.LOGIN_ERROR, HttpStatus.UNAUTHORIZED);
		}

		if (!commentService.isMyComment(member, commentId)) {
			return new ResponseEntity<String>(CommentErrorMessage.MY_COMMENT_ERROR, HttpStatus.UNAUTHORIZED);
		}

		int result = commentService.deleteComment(member, commentId);
		if (result == 0) {
			return new ResponseEntity<String>(CommentErrorMessage.SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return new ResponseEntity<String>("삭제돼었습니다.", HttpStatus.OK);
	}
}
