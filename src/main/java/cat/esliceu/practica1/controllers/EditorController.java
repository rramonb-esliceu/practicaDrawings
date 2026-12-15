package cat.esliceu.practica1.controllers;

import cat.esliceu.practica1.model.Access;
import cat.esliceu.practica1.model.Drawing;
import cat.esliceu.practica1.service.EditorService;
import cat.esliceu.practica1.service.PermissionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class EditorController {
    @Autowired
    EditorService editorService;
    @Autowired
    PermissionService permissionService;

    @GetMapping("/editor/nou")
    public String nouDibuix(Model model){
        model.addAttribute("esPropietari", true);
        model.addAttribute("potEscriure", true);
        model.addAttribute("id", 0);
        return "editor";
    }
    @GetMapping("/editor/{id}")
    public String editarDibuix(@PathVariable int id, @SessionAttribute("username") String username, Model model){
        Drawing dibuix = editorService.obtenirDibuix(id);
        if (dibuix == null){
            return "redirect:/llista";
        }
        Access access = permissionService.accessFor(dibuix, username);
        if (access == Access.NONE || permissionService.isTrashedFor(dibuix, username)) {
            return "redirect:/llista";
        }
        model.addAttribute("esPropietari", access == Access.OWNER);
        model.addAttribute("potEscriure", access == Access.OWNER || access == Access.WRITE);
        model.addAttribute("dibuix", dibuix);
        model.addAttribute("id", dibuix.getId());
        model.addAttribute("versions", editorService.obtenirVersions(id, username));
        return "editor";
    }
    @PostMapping("/editor/desa")
    public String desarDibuix(@SessionAttribute("username") String username, @RequestParam int id, @RequestParam String nom, @RequestParam int amplada, @RequestParam int alcada, @RequestParam String formes){
        editorService.desarDibuix(id, username, nom, amplada, alcada, formes);
        return "redirect:/llista";
    }

    @PostMapping("/editor/autodesa")
    @ResponseBody
    public int autodesarDibuix(@SessionAttribute("username") String username, @RequestParam int id, @RequestParam String nom, @RequestParam int amplada, @RequestParam int alcada, @RequestParam String formes) {
        return editorService.desarDibuix(id, username, nom, amplada, alcada, formes);
    }

    @PostMapping("/editor/{id}/versio/{versionId}/restaura")
    public String restaurarVersio(@PathVariable int id, @PathVariable int versionId, @SessionAttribute("username") String username){
        editorService.restaurarVersio(id, versionId, username);
        return "redirect:/editor/" + id;
    }

    @PostMapping("/editor/{id}/versio/{versionId}/copia")
    public String copiarVersio(@PathVariable int id, @PathVariable int versionId,
                               @SessionAttribute("username") String username) {
        editorService.copiarVersio(id, versionId, username);
        return "redirect:/llista";
    }
}
