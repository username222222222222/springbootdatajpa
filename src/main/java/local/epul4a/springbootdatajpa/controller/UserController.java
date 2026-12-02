package local.epul4a.springbootdatajpa.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import local.epul4a.springbootdatajpa.form.UserForm;
import local.epul4a.springbootdatajpa.model.User;
import local.epul4a.springbootdatajpa.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {
    private static final String FORM_NAME = "userForm";
    private static final String SUBMITTED_FORM = UserController.class.getName() + ".submittedForm";
    private static final int PAGE_SIZE = 10;

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(defaultValue = "") String email,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        String search = email.strip();
        model.addAttribute("email", search);
        if (search.isEmpty()) {
            int pageNumber = Math.clamp(page, 0, Integer.MAX_VALUE / PAGE_SIZE);
            Page<User> users = userService.getUsers(PageRequest.of(pageNumber, PAGE_SIZE, Sort.by("username")));
            model.addAttribute("users", users.getContent());
            model.addAttribute("userPage", users);
        } else {
            model.addAttribute("users", userService.searchByEmail(search));
        }
        return "users";
    }

    @GetMapping("/add-user")
    public String showUserForm(Model model) {
        model.addAttribute(FORM_NAME, new UserForm());
        return "add-user";
    }

    @PostMapping("/add-user")
    public String addUser(@Valid @ModelAttribute(FORM_NAME) UserForm form, BindingResult result,
                          HttpServletRequest request) {
        rejectDuplicates(form, result);
        if (result.hasErrors()) {
            return "add-user";
        }

        request.setAttribute(SUBMITTED_FORM, form);
        userService.saveUser(new User(form.getUsername(), form.getEmail()));
        return "redirect:/users";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDuplicateUser(DataIntegrityViolationException exception, HttpServletRequest request,
                                      Model model) {
        if (!(request.getAttribute(SUBMITTED_FORM) instanceof UserForm form)) {
            throw exception;
        }

        // The save transaction has rolled back, so the committed duplicate can now be queried.
        BindingResult result = new BeanPropertyBindingResult(form, FORM_NAME);
        rejectDuplicates(form, result);
        if (!result.hasErrors()) {
            throw exception;
        }

        model.addAllAttributes(result.getModel());
        return "add-user";
    }

    private void rejectDuplicates(UserForm form, BindingResult result) {
        if (!result.hasFieldErrors("username") && userService.usernameExists(form.getUsername())) {
            result.rejectValue("username", "username.duplicate", "Ce nom d'utilisateur est déjà utilisé.");
        }
        if (!result.hasFieldErrors("email") && userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "email.duplicate", "Cette adresse e-mail est déjà utilisée.");
        }
    }
}
